package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Warning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WarningMapper extends BaseMapper<Warning> {

    @Select("SELECT w.*, u.name AS student_name, u.username AS student_no, " +
            "u.major, c.course_name " +
            "FROM warning w " +
            "LEFT JOIN user u ON w.student_id = u.id " +
            "LEFT JOIN course c ON w.related_course_id = c.id " +
            "WHERE w.student_id = #{studentId} AND w.status = 1 " +
            "ORDER BY w.create_time DESC")
    List<Warning> selectByStudentIdWithDetail(@Param("studentId") Long studentId);

    @Select("SELECT COUNT(*) FROM warning w WHERE w.student_id = #{studentId} AND w.is_read = 0 AND w.status = 1")
    Long countUnreadByStudentId(@Param("studentId") Long studentId);
}
