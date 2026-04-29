package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Evaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EvaluationMapper extends BaseMapper<Evaluation> {

    @Select("SELECT e.*, u.name AS student_name, t.name AS teacher_name, " +
            "c.course_code, c.course_name " +
            "FROM evaluation e " +
            "LEFT JOIN user u ON e.student_id = u.id " +
            "LEFT JOIN user t ON e.teacher_id = t.id " +
            "LEFT JOIN course c ON e.course_id = c.id " +
            "WHERE e.teacher_id = #{teacherId} AND e.status = 1 " +
            "ORDER BY e.create_time DESC")
    List<Evaluation> selectByTeacherIdWithDetail(@Param("teacherId") Long teacherId);

    @Select("SELECT e.*, u.name AS student_name, t.name AS teacher_name, " +
            "c.course_code, c.course_name " +
            "FROM evaluation e " +
            "LEFT JOIN user u ON e.student_id = u.id " +
            "LEFT JOIN user t ON e.teacher_id = t.id " +
            "LEFT JOIN course c ON e.course_id = c.id " +
            "WHERE e.student_id = #{studentId} AND e.status = 1 " +
            "ORDER BY e.create_time DESC")
    List<Evaluation> selectByStudentIdWithDetail(@Param("studentId") Long studentId);

    @Select("SELECT AVG(e.score) FROM evaluation e " +
            "WHERE e.teacher_id = #{teacherId} AND e.status = 1")
    Double selectAvgScoreByTeacherId(@Param("teacherId") Long teacherId);
}
