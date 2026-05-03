package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("course_swap_apply")
public class CourseSwapApply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long originalScheduleId;
    private Long teacherId;
    private Integer targetWeekday;
    private Integer targetStartSection;
    private Integer targetEndSection;
    private Long targetClassroomId;
    private Integer startWeek;
    private Integer endWeek;
    private String reason;
    private Long applicantId;
    private Long reviewerId;
    private String reviewComment;
    private Integer status;
    private LocalDateTime applyTime;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private Long courseId;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String courseCode;
    @TableField(exist = false)
    private Integer originalWeekday;
    @TableField(exist = false)
    private Integer originalStartSection;
    @TableField(exist = false)
    private Integer originalEndSection;
    @TableField(exist = false)
    private Long originalClassroomId;
    @TableField(exist = false)
    private String originalClassroomName;
    @TableField(exist = false)
    private String targetClassroomName;
    @TableField(exist = false)
    private String reviewerName;
}
