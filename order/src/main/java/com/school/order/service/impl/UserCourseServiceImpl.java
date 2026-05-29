package com.school.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.school.order.entity.UserCourse;
import com.school.order.mapper.UserCourseMapper;
import com.school.order.service.UserCourseService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserCourseServiceImpl extends ServiceImpl<UserCourseMapper, UserCourse> implements UserCourseService {

    @Override
    public boolean hasPurchased(Long userId, Long courseId) {
        return count(new LambdaQueryWrapper<UserCourse>()
                .eq(UserCourse::getUserId, userId)
                .eq(UserCourse::getCourseId, courseId)) > 0;
    }

    @Override
    public List<Long> getPurchasedCourseIds(Long userId) {
        List<UserCourse> list = list(new LambdaQueryWrapper<UserCourse>()
                .eq(UserCourse::getUserId, userId));
        return list.stream()
                .map(UserCourse::getCourseId)
                .collect(Collectors.toList());
    }

    @Override
    public void addPurchase(Long userId, Long courseId, Long orderId) {
        UserCourse userCourse = UserCourse.builder()
                .userId(userId)
                .courseId(courseId)
                .orderId(orderId)
                .purchaseTime(LocalDateTime.now())
                .build();
        save(userCourse);
    }
}
