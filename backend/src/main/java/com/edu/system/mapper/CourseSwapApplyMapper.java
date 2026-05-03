package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.CourseSwapApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseSwapApplyMapper extends BaseMapper<CourseSwapApply> {

    @Select("SELECT csa.*, u.name AS teacher_name, " +
            "s.course_id, c.course_name, c.course_code, " +
            "s.weekday AS original_weekday, " +
            "s.start_section AS original_start_section, " +
            "s.end_section AS original_end_section, " +
            "s.classroom_id AS original_classroom_id, " +
            "cr1.room_name AS original_classroom_name, " +
            "cr2.room_name AS target_classroom_name, " +
            "ru.name AS reviewer_name " +
            "FROM course_swap_apply csa " +
            "LEFT JOIN user u ON csa.teacher_id = u.id " +
            "LEFT JOIN schedule s ON csa.original_schedule_id = s.id " +
            "LEFT JOIN course c ON s.course_id = c.id " +
            "LEFT JOIN classroom cr1 ON s.classroom_id = cr1.id " +
            "LEFT JOIN classroom cr2 ON csa.target_classroom_id = cr2.id " +
            "LEFT JOIN user ru ON csa.reviewer_id = ru.id " +
            "WHERE csa.status = #{status} " +
            "ORDER BY csa.apply_time DESC")
    List<CourseSwapApply> selectByStatusWithDetail(@Param("status") Integer status);

    @Select("SELECT csa.*, u.name AS teacher_name, " +
            "s.course_id, c.course_name, c.course_code, " +
            "s.weekday AS original_weekday, " +
            "s.start_section AS original_start_section, " +
            "s.end_section AS original_end_section, " +
            "s.classroom_id AS original_classroom_id, " +
            "cr1.room_name AS original_classroom_name, " +
            "cr2.room_name AS target_classroom_name, " +
            "ru.name AS reviewer_name " +
            "FROM course_swap_apply csa " +
            "LEFT JOIN user u ON csa.teacher_id = u.id " +
            "LEFT JOIN schedule s ON csa.original_schedule_id = s.id " +
            "LEFT JOIN course c ON s.course_id = c.id " +
            "LEFT JOIN classroom cr1 ON s.classroom_id = cr1.id " +
            "LEFT JOIN classroom cr2 ON csa.target_classroom_id = cr2.id " +
            "LEFT JOIN user ru ON csa.reviewer_id = ru.id " +
            "WHERE csa.teacher_id = #{teacherId} " +
            "ORDER BY csa.apply_time DESC")
    List<CourseSwapApply> selectByTeacherIdWithDetail(@Param("teacherId") Long teacherId);
}
