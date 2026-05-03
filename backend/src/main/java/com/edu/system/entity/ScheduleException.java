package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("schedule_exception")
public class ScheduleException {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long originalScheduleId;
    private Long courseSwapApplyId;
    private Long courseId;
    private Long teacherId;
    private Long classroomId;
    private Integer weekday;
    private Integer startSection;
    private Integer endSection;
    private Integer startWeek;
    private Integer endWeek;
    private String exceptionType;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String courseCode;
    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private String classroomName;
    @TableField(exist = false)
    private String building;
    @TableField(exist = false)
    private Integer originalWeekday;
    @TableField(exist = false)
    private Integer originalStartSection;
    @TableField(exist = false)
    private Integer originalEndSection;
}
