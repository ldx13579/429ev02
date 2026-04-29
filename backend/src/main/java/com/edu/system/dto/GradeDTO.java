package com.edu.system.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GradeDTO {
    private Long studentCourseId;
    private Long studentId;
    private Long courseId;
    private BigDecimal dailyScore;
    private BigDecimal finalScore;
}
