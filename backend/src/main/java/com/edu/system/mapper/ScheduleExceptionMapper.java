package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.ScheduleException;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ScheduleExceptionMapper extends BaseMapper<ScheduleException> {

    @Select("SELECT se.*, c.course_name, c.course_code, " +
            "u.name AS teacher_name, cr.room_name, cr.building, " +
            "s.weekday AS original_weekday, " +
            "s.start_section AS original_start_section, " +
            "s.end_section AS original_end_section " +
            "FROM schedule_exception se " +
            "LEFT JOIN course c ON se.course_id = c.id " +
            "LEFT JOIN user u ON se.teacher_id = u.id " +
            "LEFT JOIN classroom cr ON se.classroom_id = cr.id " +
            "LEFT JOIN schedule s ON se.original_schedule_id = s.id " +
            "WHERE se.teacher_id = #{teacherId} AND se.status = 1 " +
            "ORDER BY se.start_week")
    List<ScheduleException> selectByTeacherIdWithDetail(@Param("teacherId") Long teacherId);

    @Select("SELECT se.*, c.course_name, c.course_code, " +
            "u.name AS teacher_name, cr.room_name, cr.building, " +
            "s.weekday AS original_weekday, " +
            "s.start_section AS original_start_section, " +
            "s.end_section AS original_end_section " +
            "FROM schedule_exception se " +
            "LEFT JOIN course c ON se.course_id = c.id " +
            "LEFT JOIN user u ON se.teacher_id = u.id " +
            "LEFT JOIN classroom cr ON se.classroom_id = cr.id " +
            "LEFT JOIN schedule s ON se.original_schedule_id = s.id " +
            "WHERE se.course_swap_apply_id = #{applyId} AND se.status = 1")
    List<ScheduleException> selectByApplyIdWithDetail(@Param("applyId") Long applyId);

    @Select("SELECT se.*, c.course_name, c.course_code, " +
            "u.name AS teacher_name, cr.room_name, cr.building, " +
            "s.weekday AS original_weekday, " +
            "s.start_section AS original_start_section, " +
            "s.end_section AS original_end_section " +
            "FROM schedule_exception se " +
            "LEFT JOIN course c ON se.course_id = c.id " +
            "LEFT JOIN user u ON se.teacher_id = u.id " +
            "LEFT JOIN classroom cr ON se.classroom_id = cr.id " +
            "LEFT JOIN schedule s ON se.original_schedule_id = s.id " +
            "WHERE se.original_schedule_id = #{scheduleId} AND se.status = 1")
    List<ScheduleException> selectByOriginalScheduleIdWithDetail(@Param("scheduleId") Long scheduleId);
}
