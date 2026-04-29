package com.edu.system.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AttendanceDTO {
    private Long scheduleId;
    private Long studentId;
    private Long courseId;
    private Long teacherId;
    private LocalDate attendanceDate;
    private Integer weekday;
    private Integer section;
    private String status;
    private String remark;
}
