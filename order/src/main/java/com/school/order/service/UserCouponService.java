package com.school.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.school.order.entity.UserCoupon;

public interface UserCouponService extends IService<UserCoupon> {

    void markAsUsed(Long userCouponId, Long orderId);

    UserCoupon getByUserIdAndCouponId(Long userId, Long couponId);
}
