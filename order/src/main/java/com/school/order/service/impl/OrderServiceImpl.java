package com.school.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.api.course.CourseClient;
import com.school.api.course.CourseDTO;
import com.school.api.result.Result;
import com.school.order.common.enums.CouponStatusEnum;
import com.school.order.common.enums.OrderStatusEnum;
import com.school.order.dto.CreateOrderDTO;
import com.school.order.entity.Coupon;
import com.school.order.entity.Order;
import com.school.order.entity.UserCoupon;
import com.school.order.mapper.OrderMapper;
import com.school.order.service.CouponService;
import com.school.order.service.OrderService;
import com.school.order.service.UserCouponService;
import com.school.order.service.UserCourseService;
import com.school.order.vo.CouponVO;
import com.school.order.vo.OrderPreviewVO;
import com.school.order.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final CourseClient courseClient;
    private final CouponService couponService;
    private final UserCouponService userCouponService;
    private final UserCourseService userCourseService;

    @Override
    public OrderPreviewVO preview(Long userId, Long courseId, Long couponId) {
        Result<CourseDTO> courseResult = courseClient.getById(courseId);
        if (courseResult.getCode() != 200 || courseResult.getData() == null) {
            throw new RuntimeException("课程不存在");
        }
        CourseDTO course = courseResult.getData();

        List<CouponVO> availableCoupons = couponService.getMyAvailableCoupons(userId);

        BigDecimal originalPrice = course.getPrice();
        BigDecimal discountAmount = BigDecimal.ZERO;
        String couponName = null;

        if (couponId != null) {
            CouponVO selectedCoupon = availableCoupons.stream()
                    .filter(c -> c.getId().equals(couponId))
                    .findFirst()
                    .orElse(null);
            if (selectedCoupon != null) {
                discountAmount = selectedCoupon.getAmount();
                couponName = selectedCoupon.getName();
            }
        }

        BigDecimal payAmount = originalPrice.subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        return OrderPreviewVO.builder()
                .courseId(course.getId())
                .courseName(course.getName())
                .courseImage(course.getImageUrl())
                .courseTeacher(course.getTeacher())
                .originalPrice(originalPrice)
                .availableCoupons(availableCoupons)
                .selectedCouponId(couponId)
                .couponName(couponName)
                .discountAmount(discountAmount)
                .payAmount(payAmount)
                .build();
    }

    @Override
    @Transactional
    public OrderVO create(Long userId, CreateOrderDTO dto) {
        if (userCourseService.hasPurchased(userId, dto.getCourseId())) {
            throw new RuntimeException("已购买过该课程");
        }

        Result<CourseDTO> courseResult = courseClient.getById(dto.getCourseId());
        if (courseResult.getCode() != 200 || courseResult.getData() == null) {
            throw new RuntimeException("课程不存在");
        }
        CourseDTO course = courseResult.getData();

        BigDecimal originalPrice = course.getPrice();
        BigDecimal discountAmount = BigDecimal.ZERO;
        String couponName = null;

        if (dto.getCouponId() != null) {
            UserCoupon userCoupon = userCouponService.getByUserIdAndCouponId(userId, dto.getCouponId());
            if (userCoupon == null || userCoupon.getStatus() != CouponStatusEnum.UNUSED.getCode()) {
                throw new RuntimeException("优惠券不可用");
            }
            Coupon coupon = couponService.getById(dto.getCouponId());
            if (coupon != null) {
                discountAmount = coupon.getAmount();
                couponName = coupon.getName();
            }
        }

        BigDecimal payAmount = originalPrice.subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        String orderNo = generateOrderNo();

        Order order = Order.builder()
                .orderNo(orderNo)
                .userId(userId)
                .courseId(dto.getCourseId())
                .originalPrice(originalPrice)
                .couponId(dto.getCouponId())
                .discountAmount(discountAmount)
                .payAmount(payAmount)
                .status(OrderStatusEnum.UNPAID.getCode())
                .build();

        save(order);

        return buildOrderVO(order, course, couponName);
    }

    @Override
    @Transactional
    public Boolean pay(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != OrderStatusEnum.UNPAID.getCode()) {
            throw new RuntimeException("订单状态异常");
        }

        order.setStatus(OrderStatusEnum.PAID.getCode());
        order.setPayTime(LocalDateTime.now());
        updateById(order);

        if (order.getCouponId() != null) {
            userCouponService.markAsUsed(order.getCouponId(), orderId);
        }

        userCourseService.addPurchase(userId, order.getCourseId(), orderId);

        return true;
    }

    @Override
    public Boolean cancel(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != OrderStatusEnum.UNPAID.getCode()) {
            throw new RuntimeException("订单状态异常");
        }

        order.setStatus(OrderStatusEnum.CANCELLED.getCode());
        updateById(order);
        return true;
    }

    @Override
    public OrderVO getDetail(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }

        Result<CourseDTO> courseResult = courseClient.getById(order.getCourseId());
        CourseDTO course = courseResult.getData();

        String couponName = null;
        if (order.getCouponId() != null) {
            Coupon coupon = couponService.getById(order.getCouponId());
            if (coupon != null) {
                couponName = coupon.getName();
            }
        }

        return buildOrderVO(order, course, couponName);
    }

    @Override
    public List<OrderVO> getUserOrders(Long userId) {
        List<Order> orders = list(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime));

        return orders.stream().map(order -> {
            Result<CourseDTO> courseResult = courseClient.getById(order.getCourseId());
            CourseDTO course = courseResult.getData();

            String couponName = null;
            if (order.getCouponId() != null) {
                Coupon coupon = couponService.getById(order.getCouponId());
                if (coupon != null) {
                    couponName = coupon.getName();
                }
            }

            return buildOrderVO(order, course, couponName);
        }).collect(Collectors.toList());
    }

    @Override
    public void cancelTimeoutOrders() {
        LocalDateTime timeout = LocalDateTime.now().minusHours(2);
        List<Order> timeoutOrders = list(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatusEnum.UNPAID.getCode())
                .lt(Order::getCreateTime, timeout));

        if (!timeoutOrders.isEmpty()) {
            timeoutOrders.forEach(order -> order.setStatus(OrderStatusEnum.CANCELLED.getCode()));
            updateBatchById(timeoutOrders);
        }
    }

    private OrderVO buildOrderVO(Order order, CourseDTO course, String couponName) {
        return OrderVO.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .courseId(order.getCourseId())
                .courseName(course != null ? course.getName() : null)
                .courseImage(course != null ? course.getImageUrl() : null)
                .courseTeacher(course != null ? course.getTeacher() : null)
                .originalPrice(order.getOriginalPrice())
                .couponId(order.getCouponId())
                .couponName(couponName)
                .discountAmount(order.getDiscountAmount())
                .payAmount(order.getPayAmount())
                .status(order.getStatus())
                .statusDesc(OrderStatusEnum.fromCode(order.getStatus()).getDesc())
                .payTime(order.getPayTime())
                .createTime(order.getCreateTime())
                .build();
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        return "ORD" + timestamp + random;
    }
}
