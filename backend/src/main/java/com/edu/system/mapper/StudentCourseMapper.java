package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.StudentCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StudentCourseMapper extends BaseMapper<StudentCourse> {

    @Select("SELECT sc.*, c.course_name, c.course_code, c.credits, u.name AS teacher_name " +
            "FROM student_course sc " +
            "LEFT JOIN course c ON sc.course_id = c.id " +
            "LEFT JOIN user u ON c.teacher_id = u.id " +
            "WHERE sc.student_id = #{studentId} AND sc.status = 1")
    List<StudentCourse> selectByStudentIdWithCourse(@Param("studentId") Long studentId);

    @Select("SELECT sc.*, u.name AS student_name, c.course_name, c.course_code " +
            "FROM student_course sc " +
            "LEFT JOIN user u ON sc.student_id = u.id " +
            "LEFT JOIN course c ON sc.course_id = c.id " +
            "WHERE sc.course_id = #{courseId} AND sc.status = 1")
    List<StudentCourse> selectByCourseIdWithStudent(@Param("courseId") Long courseId);
}
