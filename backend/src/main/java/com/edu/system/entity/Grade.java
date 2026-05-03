package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("grade")
public class Grade {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentCourseId;
    private Long studentId;
    private Long courseId;
    private BigDecimal dailyScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private BigDecimal gpa;
    private Integer isPassed;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String courseCode;
    @TableField(exist = false)
    private BigDecimal credits;
}
