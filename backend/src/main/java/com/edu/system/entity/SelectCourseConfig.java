package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("select_course_config")
public class SelectCourseConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String semester;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime dropEndTime;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
