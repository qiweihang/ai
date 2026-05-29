package com.school.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.school.order.dto.CreateOrderDTO;
import com.school.order.entity.Order;
import com.school.order.vo.OrderPreviewVO;
import com.school.order.vo.OrderVO;

import java.util.List;

public interface OrderService extends IService<Order> {

    OrderPreviewVO preview(Long userId, Long courseId, Long couponId);

    OrderVO create(Long userId, CreateOrderDTO dto);

    Boolean pay(Long userId, Long orderId);

    Boolean cancel(Long userId, Long orderId);

    OrderVO getDetail(Long userId, Long orderId);

    List<OrderVO> getUserOrders(Long userId);

    void cancelTimeoutOrders();
}
