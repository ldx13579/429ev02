package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("makeup_exam_student")
public class MakeupExamStudent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long makeupExamId;
    private Long studentId;
    private Long courseId;
    private BigDecimal originalScore;
    private BigDecimal makeupScore;
    private Integer isPassed;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String studentNo;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private LocalDate examDate;
    @TableField(exist = false)
    private Integer startSection;
    @TableField(exist = false)
    private Integer endSection;
}
