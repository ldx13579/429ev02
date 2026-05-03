package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Homework;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HomeworkMapper extends BaseMapper<Homework> {

    @Select("SELECT h.*, c.course_name, u.name AS teacher_name " +
            "FROM homework h " +
            "LEFT JOIN course c ON h.course_id = c.id " +
            "LEFT JOIN user u ON h.teacher_id = u.id " +
            "WHERE h.teacher_id = #{teacherId} AND h.status = 1 " +
            "ORDER BY h.publish_time DESC")
    List<Homework> selectByTeacherIdWithDetail(@Param("teacherId") Long teacherId);

    @Select("SELECT h.*, c.course_name, u.name AS teacher_name " +
            "FROM homework h " +
            "LEFT JOIN course c ON h.course_id = c.id " +
            "LEFT JOIN user u ON h.teacher_id = u.id " +
            "WHERE h.course_id = #{courseId} AND h.status = 1 " +
            "ORDER BY h.publish_time DESC")
    List<Homework> selectByCourseIdWithDetail(@Param("courseId") Long courseId);
}
