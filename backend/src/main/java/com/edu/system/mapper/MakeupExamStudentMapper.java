package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.MakeupExamStudent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MakeupExamStudentMapper extends BaseMapper<MakeupExamStudent> {

    @Select("SELECT mes.*, u.name AS student_name, u.username AS student_no, " +
            "c.course_name, me.exam_date, me.start_section, me.end_section " +
            "FROM makeup_exam_student mes " +
            "LEFT JOIN user u ON mes.student_id = u.id " +
            "LEFT JOIN course c ON mes.course_id = c.id " +
            "LEFT JOIN makeup_exam me ON mes.makeup_exam_id = me.id " +
            "WHERE mes.makeup_exam_id = #{makeupExamId} AND mes.status = 1")
    List<MakeupExamStudent> selectByMakeupExamIdWithDetail(@Param("makeupExamId") Long makeupExamId);

    @Select("SELECT mes.*, u.name AS student_name, u.username AS student_no, " +
            "c.course_name, me.exam_date, me.start_section, me.end_section " +
            "FROM makeup_exam_student mes " +
            "LEFT JOIN user u ON mes.student_id = u.id " +
            "LEFT JOIN course c ON mes.course_id = c.id " +
            "LEFT JOIN makeup_exam me ON mes.makeup_exam_id = me.id " +
            "WHERE mes.student_id = #{studentId} AND mes.status = 1 " +
            "ORDER BY me.exam_date DESC")
    List<MakeupExamStudent> selectByStudentIdWithDetail(@Param("studentId") Long studentId);
}
