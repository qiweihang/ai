package com.school.api.course;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {

    private Long id;

    private String name;

    private BigDecimal price;

    private String usePeople;

    private String teacher;

    private String description;

    private String imageUrl;

}
