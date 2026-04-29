package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {

    @Select("SELECT s.*, c.course_name, c.course_code, u.name AS teacher_name, cr.room_name AS classroom_name, cr.building " +
            "FROM schedule s " +
            "LEFT JOIN course c ON s.course_id = c.id " +
            "LEFT JOIN user u ON s.teacher_id = u.id " +
            "LEFT JOIN classroom cr ON s.classroom_id = cr.id " +
            "WHERE s.status = 1")
    List<Schedule> selectScheduleListWithDetail();

    @Select("SELECT s.*, c.course_name, c.course_code, u.name AS teacher_name, cr.room_name AS classroom_name, cr.building " +
            "FROM schedule s " +
            "LEFT JOIN course c ON s.course_id = c.id " +
            "LEFT JOIN user u ON s.teacher_id = u.id " +
            "LEFT JOIN classroom cr ON s.classroom_id = cr.id " +
            "WHERE s.teacher_id = #{teacherId} AND s.status = 1")
    List<Schedule> selectByTeacherIdWithDetail(@Param("teacherId") Long teacherId);

    @Select("SELECT s.*, c.course_name, c.course_code, u.name AS teacher_name, cr.room_name AS classroom_name, cr.building " +
            "FROM schedule s " +
            "LEFT JOIN course c ON s.course_id = c.id " +
            "LEFT JOIN user u ON s.teacher_id = u.id " +
            "LEFT JOIN classroom cr ON s.classroom_id = cr.id " +
            "WHERE s.id = #{id}")
    Schedule selectByIdWithDetail(@Param("id") Long id);
}
