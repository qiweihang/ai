package com.school.order.controller;

import com.school.order.common.result.Result;
import com.school.order.dto.CreateOrderDTO;
import com.school.order.service.OrderService;
import com.school.order.service.UserCourseService;
import com.school.order.utils.UserContext;
import com.school.order.vo.OrderPreviewVO;
import com.school.order.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserCourseService userCourseService;

    @PostMapping("/preview")
    public Result<OrderPreviewVO> preview(@RequestParam Long courseId, @RequestParam(required = false) Long couponId) {
        Long userId = UserContext.getUser();
        return Result.ok(orderService.preview(userId, courseId, couponId));
    }

    @PostMapping("/create")
    public Result<OrderVO> create(@RequestBody CreateOrderDTO dto) {
        Long userId = UserContext.getUser();
        return Result.ok(orderService.create(userId, dto));
    }

    @PostMapping("/pay/{id}")
    public Result<Boolean> pay(@PathVariable Long id) {
        Long userId = UserContext.getUser();
        return Result.ok(orderService.pay(userId, id));
    }

    @PostMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id) {
        Long userId = UserContext.getUser();
        return Result.ok(orderService.cancel(userId, id));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> getDetail(@PathVariable Long id) {
        Long userId = UserContext.getUser();
        return Result.ok(orderService.getDetail(userId, id));
    }

    @GetMapping("/list")
    public Result<List<OrderVO>> list() {
        Long userId = UserContext.getUser();
        return Result.ok(orderService.getUserOrders(userId));
    }

    @GetMapping("/bought")
    public Result<List<Long>> boughtCourseIds() {
        Long userId = UserContext.getUser();
        return Result.ok(userCourseService.getPurchasedCourseIds(userId));
    }
}
