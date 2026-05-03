package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Grade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GradeMapper extends BaseMapper<Grade> {

    @Select("SELECT g.*, u.name AS student_name, c.course_name, c.course_code, c.credits " +
            "FROM grade g " +
            "LEFT JOIN user u ON g.student_id = u.id " +
            "LEFT JOIN course c ON g.course_id = c.id " +
            "WHERE g.student_id = #{studentId} AND g.status >= 1")
    List<Grade> selectByStudentIdWithCourse(@Param("studentId") Long studentId);

    @Select("SELECT g.*, u.name AS student_name, c.course_name, c.course_code " +
            "FROM grade g " +
            "LEFT JOIN user u ON g.student_id = u.id " +
            "LEFT JOIN course c ON g.course_id = c.id " +
            "WHERE g.course_id = #{courseId}")
    List<Grade> selectByCourseIdWithStudent(@Param("courseId") Long courseId);
}
