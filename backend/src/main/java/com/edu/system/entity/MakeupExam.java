package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("makeup_exam")
public class MakeupExam {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private Long classroomId;
    private LocalDate examDate;
    private Integer startSection;
    private Integer endSection;
    private Integer totalStudents;
    private Integer batchNumber;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String courseCode;
    @TableField(exist = false)
    private String classroomName;
    @TableField(exist = false)
    private String building;
    @TableField(exist = false)
    private Long teacherId;
    @TableField(exist = false)
    private String teacherName;
}
