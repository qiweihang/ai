package com.school.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.school.order.entity.Coupon;
import com.school.order.vo.CouponVO;

import java.util.List;

public interface CouponService extends IService<Coupon> {

    List<CouponVO> getAllCoupons();

    Boolean claim(Long userId, Long couponId);

    List<CouponVO> getMyCoupons(Long userId);

    List<CouponVO> getMyAvailableCoupons(Long userId);
}
