package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.MakeupExam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MakeupExamMapper extends BaseMapper<MakeupExam> {

    @Select("SELECT me.*, c.course_name, c.course_code, " +
            "cr.room_name, cr.building, c.teacher_id, u.name AS teacher_name " +
            "FROM makeup_exam me " +
            "LEFT JOIN course c ON me.course_id = c.id " +
            "LEFT JOIN classroom cr ON me.classroom_id = cr.id " +
            "LEFT JOIN user u ON c.teacher_id = u.id " +
            "WHERE me.status = 1 " +
            "ORDER BY me.exam_date, me.start_section")
    List<MakeupExam> selectAllWithDetail();

    @Select("SELECT me.*, c.course_name, c.course_code, " +
            "cr.room_name, cr.building, c.teacher_id, u.name AS teacher_name " +
            "FROM makeup_exam me " +
            "LEFT JOIN course c ON me.course_id = c.id " +
            "LEFT JOIN classroom cr ON me.classroom_id = cr.id " +
            "LEFT JOIN user u ON c.teacher_id = u.id " +
            "WHERE me.course_id = #{courseId} AND me.status = 1 " +
            "ORDER BY me.exam_date, me.start_section")
    List<MakeupExam> selectByCourseIdWithDetail(@Param("courseId") Long courseId);
}
