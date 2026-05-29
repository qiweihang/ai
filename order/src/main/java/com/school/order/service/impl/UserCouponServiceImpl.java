package com.school.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.order.common.enums.CouponStatusEnum;
import com.school.order.entity.UserCoupon;
import com.school.order.mapper.UserCouponMapper;
import com.school.order.service.UserCouponService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements UserCouponService {

    @Override
    public void markAsUsed(Long userCouponId, Long orderId) {
        UserCoupon userCoupon = getById(userCouponId);
        if (userCoupon != null) {
            userCoupon.setStatus(CouponStatusEnum.USED.getCode());
            userCoupon.setUsedTime(LocalDateTime.now());
            userCoupon.setOrderId(orderId);
            updateById(userCoupon);
        }
    }

    @Override
    public UserCoupon getByUserIdAndCouponId(Long userId, Long couponId) {
        return getOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, CouponStatusEnum.UNUSED.getCode())
                .last("limit 1"));
    }
}
