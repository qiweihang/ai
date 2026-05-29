package com.school.ask.common.result;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.NumberUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Optional;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseInfo {

    private Long id;

    private String name;

    private BigDecimal price;

    private String usePeople;

    private String teacher;

    private String description;

    private String imageUrl;
    /**
     * 将CourseBaseInfoDTO转换为CourseInfo对象
     *
     * @param courseBaseInfoDTO 课程基础信息数据传输对象（包含原始课程数据）
     * @return 转换后的课程信息实体对象（包含格式化后的价格和详情页URL）
     */
//    public static CourseInfo of(CourseBaseInfoDTO courseBaseInfoDTO) {
//        if (null == courseBaseInfoDTO) {
//            return null;
//        }
//        // 基础对象属性拷贝（忽略转换错误）
//        CourseInfo courseInfo = BeanUtil.toBeanIgnoreError(courseBaseInfoDTO, CourseInfo.class);
//
//        // 价格格式化处理：分转元 -> 四舍五入保留两位小数 -> 默认值0.0
//        courseInfo.setPrice(Optional.ofNullable(courseBaseInfoDTO.getPrice())
//                .map(num -> num.doubleValue() / 100d)
//                .map(num -> NumberUtil.round(num, 2).doubleValue())
//                .orElse(0.0d));
//
//        return courseInfo;
//    }
}