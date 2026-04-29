package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("program_course")
public class ProgramCourse {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long programId;
    private Long courseId;
    private String courseType;
    private String semester;
    private Integer sortOrder;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String courseCode;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private java.math.BigDecimal credits;
    @TableField(exist = false)
    private String teacherName;
}
