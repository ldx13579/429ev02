package com.edu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("program")
public class Program {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String programName;
    private String major;
    private String department;
    private String grade;
    private BigDecimal totalCredits;
    private BigDecimal majorCredits;
    private BigDecimal electiveCredits;
    private BigDecimal generalCredits;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
