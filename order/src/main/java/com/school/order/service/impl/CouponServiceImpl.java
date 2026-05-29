package com.school.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.order.common.enums.CouponStatusEnum;
import com.school.order.entity.Coupon;
import com.school.order.entity.UserCoupon;
import com.school.order.mapper.CouponMapper;
import com.school.order.service.CouponService;
import com.school.order.service.UserCouponService;
import com.school.order.vo.CouponVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private final UserCouponService userCouponService;

    @Override
    public List<CouponVO> getAllCoupons() {
        List<Coupon> coupons = list();
        return coupons.stream()
                .map(c -> CouponVO.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .amount(c.getAmount())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public Boolean claim(Long userId, Long couponId) {
        Coupon coupon = getById(couponId);
        if (coupon == null) {
            throw new RuntimeException("优惠券不存在");
        }

        UserCoupon userCoupon = UserCoupon.builder()
                .userId(userId)
                .couponId(couponId)
                .status(CouponStatusEnum.UNUSED.getCode())
                .build();

        return userCouponService.save(userCoupon);
    }

    @Override
    public List<CouponVO> getMyCoupons(Long userId) {
        List<UserCoupon> userCoupons = userCouponService.list(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId));

        return userCoupons.stream().map(uc -> {
            Coupon coupon = getById(uc.getCouponId());
            return CouponVO.builder()
                    .id(coupon != null ? coupon.getId() : null)
                    .userCouponId(uc.getId())
                    .name(coupon != null ? coupon.getName() : null)
                    .amount(coupon != null ? coupon.getAmount() : null)
                    .status(uc.getStatus())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<CouponVO> getMyAvailableCoupons(Long userId) {
        List<UserCoupon> userCoupons = userCouponService.list(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, CouponStatusEnum.UNUSED.getCode()));

        return userCoupons.stream().map(uc -> {
            Coupon coupon = getById(uc.getCouponId());
            return CouponVO.builder()
                    .id(coupon != null ? coupon.getId() : null)
                    .userCouponId(uc.getId())
                    .name(coupon != null ? coupon.getName() : null)
                    .amount(coupon != null ? coupon.getAmount() : null)
                    .status(uc.getStatus())
                    .build();
        }).collect(Collectors.toList());
    }
}
