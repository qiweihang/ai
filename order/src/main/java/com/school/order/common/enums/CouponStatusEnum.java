package com.school.order.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CouponStatusEnum {

    UNUSED(0, "未使用"),
    USED(1, "已使用");

    private final int code;
    private final String desc;
}
