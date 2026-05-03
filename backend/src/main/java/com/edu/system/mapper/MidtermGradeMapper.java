package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.MidtermGrade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MidtermGradeMapper extends BaseMapper<MidtermGrade> {

    @Select("SELECT mg.*, u.name AS student_name, u.username AS student_no, " +
            "c.course_name " +
            "FROM midterm_grade mg " +
            "LEFT JOIN user u ON mg.student_id = u.id " +
            "LEFT JOIN course c ON mg.course_id = c.id " +
            "WHERE mg.course_id = #{courseId}")
    List<MidtermGrade> selectByCourseIdWithDetail(@Param("courseId") Long courseId);

    @Select("SELECT mg.*, u.name AS student_name, u.username AS student_no, " +
            "c.course_name " +
            "FROM midterm_grade mg " +
            "LEFT JOIN user u ON mg.student_id = u.id " +
            "LEFT JOIN course c ON mg.course_id = c.id " +
            "WHERE mg.student_id = #{studentId}")
    List<MidtermGrade> selectByStudentIdWithDetail(@Param("studentId") Long studentId);
}
