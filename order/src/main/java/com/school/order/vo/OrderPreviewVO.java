package com.school.order.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPreviewVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long courseId;

    private String courseName;
    private String courseImage;
    private String courseTeacher;
    private BigDecimal originalPrice;

    private List<CouponVO> availableCoupons;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long selectedCouponId;

    private String couponName;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
}
