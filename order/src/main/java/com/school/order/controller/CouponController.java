package com.school.order.controller;

import com.school.order.common.result.Result;
import com.school.order.service.CouponService;
import com.school.order.utils.UserContext;
import com.school.order.vo.CouponVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/list")
    public Result<List<CouponVO>> list() {
        return Result.ok(couponService.getAllCoupons());
    }

    @PostMapping("/claim/{id}")
    public Result<Boolean> claim(@PathVariable Long id) {
        Long userId = UserContext.getUser();
        return Result.ok(couponService.claim(userId, id));
    }

    @GetMapping("/my")
    public Result<List<CouponVO>> myCoupons() {
        Long userId = UserContext.getUser();
        return Result.ok(couponService.getMyCoupons(userId));
    }
}
