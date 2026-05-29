package com.school.order.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String orderNo;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long courseId;

    private String courseName;
    private String courseImage;
    private String courseTeacher;
    private BigDecimal originalPrice;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long couponId;

    private String couponName;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer status;
    private String statusDesc;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
}
