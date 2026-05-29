package com.school.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.school.order.entity.UserCourse;

import java.util.List;

public interface UserCourseService extends IService<UserCourse> {

    boolean hasPurchased(Long userId, Long courseId);

    List<Long> getPurchasedCourseIds(Long userId);

    void addPurchase(Long userId, Long courseId, Long orderId);
}
