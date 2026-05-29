package com.school.order.schedule;

import com.school.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSchedule {

    private final OrderService orderService;

    @Scheduled(fixedRate = 300000)
    public void cancelTimeoutOrders() {
        log.info("开始扫描超时订单...");
        orderService.cancelTimeoutOrders();
        log.info("超时订单扫描完成");
    }
}
