package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {

    @Select("SELECT a.*, u.name AS student_name, c.course_name, t.name AS teacher_name " +
            "FROM attendance a " +
            "LEFT JOIN user u ON a.student_id = u.id " +
            "LEFT JOIN course c ON a.course_id = c.id " +
            "LEFT JOIN user t ON a.teacher_id = t.id " +
            "WHERE a.schedule_id = #{scheduleId} AND a.attendance_date = #{attendanceDate}")
    List<Attendance> selectByScheduleAndDate(@Param("scheduleId") Long scheduleId, @Param("attendanceDate") java.time.LocalDate attendanceDate);

    @Select("SELECT a.*, u.name AS student_name, c.course_name, t.name AS teacher_name " +
            "FROM attendance a " +
            "LEFT JOIN user u ON a.student_id = u.id " +
            "LEFT JOIN course c ON a.course_id = c.id " +
            "LEFT JOIN user t ON a.teacher_id = t.id " +
            "WHERE a.course_id = #{courseId}")
    List<Attendance> selectByCourseIdWithDetail(@Param("courseId") Long courseId);
}
