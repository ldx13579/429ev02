package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.HomeworkSubmit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HomeworkSubmitMapper extends BaseMapper<HomeworkSubmit> {

    @Select("SELECT hs.*, u.name AS student_name, u.username AS student_no, " +
            "h.title AS homework_title, h.course_id, h.deadline " +
            "FROM homework_submit hs " +
            "LEFT JOIN user u ON hs.student_id = u.id " +
            "LEFT JOIN homework h ON hs.homework_id = h.id " +
            "WHERE hs.homework_id = #{homeworkId} AND hs.status = 1")
    List<HomeworkSubmit> selectByHomeworkIdWithDetail(@Param("homeworkId") Long homeworkId);

    @Select("SELECT hs.*, u.name AS student_name, u.username AS student_no, " +
            "h.title AS homework_title, h.course_id, h.deadline " +
            "FROM homework_submit hs " +
            "LEFT JOIN user u ON hs.student_id = u.id " +
            "LEFT JOIN homework h ON hs.homework_id = h.id " +
            "WHERE hs.student_id = #{studentId} AND hs.status = 1 " +
            "ORDER BY hs.submit_time DESC")
    List<HomeworkSubmit> selectByStudentIdWithDetail(@Param("studentId") Long studentId);
}
