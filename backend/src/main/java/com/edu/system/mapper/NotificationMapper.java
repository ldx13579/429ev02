package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    @Select("<script>" +
            "SELECT n.*, u.name AS teacher_name, " +
            "su.name AS student_name, su.username AS student_no, " +
            "c.course_name " +
            "FROM notification n " +
            "LEFT JOIN user u ON n.teacher_id = u.id " +
            "LEFT JOIN user su ON n.student_id = su.id " +
            "LEFT JOIN course c ON n.course_id = c.id " +
            "WHERE n.status = 1 " +
            "<if test='teacherId != null'>" +
            "AND n.teacher_id = #{teacherId} " +
            "</if>" +
            "ORDER BY n.create_time DESC" +
            "</script>")
    List<Notification> selectByTeacherIdWithDetail(@Param("teacherId") Long teacherId);

    @Select("<script>" +
            "SELECT COUNT(*) FROM notification n " +
            "WHERE n.is_read = 0 AND n.status = 1 " +
            "<if test='teacherId != null'>" +
            "AND n.teacher_id = #{teacherId} " +
            "</if>" +
            "</script>")
    Long countUnreadByTeacherId(@Param("teacherId") Long teacherId);

    @Select("SELECT n.*, u.name AS teacher_name, " +
            "su.name AS student_name, su.username AS student_no, " +
            "c.course_name " +
            "FROM notification n " +
            "LEFT JOIN user u ON n.teacher_id = u.id " +
            "LEFT JOIN user su ON n.student_id = su.id " +
            "LEFT JOIN course c ON n.course_id = c.id " +
            "WHERE n.student_tag_id = #{tagId} AND n.status = 1")
    List<Notification> selectByTagIdWithDetail(@Param("tagId") Long tagId);
}
