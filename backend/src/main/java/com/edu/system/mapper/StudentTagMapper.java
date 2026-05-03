package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.StudentTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StudentTagMapper extends BaseMapper<StudentTag> {

    @Select("SELECT st.*, u.name AS student_name, u.username AS student_no, u.major, " +
            "c.course_name " +
            "FROM student_tag st " +
            "LEFT JOIN user u ON st.student_id = u.id " +
            "LEFT JOIN course c ON st.course_id = c.id " +
            "WHERE st.student_id = #{studentId} AND st.is_active = 1 " +
            "ORDER BY st.create_time DESC")
    List<StudentTag> selectByStudentIdWithDetail(@Param("studentId") Long studentId);

    @Select("SELECT st.*, u.name AS student_name, u.username AS student_no, u.major, " +
            "c.course_name " +
            "FROM student_tag st " +
            "LEFT JOIN user u ON st.student_id = u.id " +
            "LEFT JOIN course c ON st.course_id = c.id " +
            "WHERE st.course_id = #{courseId} AND st.is_active = 1 " +
            "ORDER BY st.create_time DESC")
    List<StudentTag> selectByCourseIdWithDetail(@Param("courseId") Long courseId);

    @Select("SELECT st.*, u.name AS student_name, u.username AS student_no, u.major, " +
            "c.course_name " +
            "FROM student_tag st " +
            "LEFT JOIN user u ON st.student_id = u.id " +
            "LEFT JOIN course c ON st.course_id = c.id " +
            "WHERE st.tag_code = #{tagCode} AND st.is_active = 1 " +
            "ORDER BY st.create_time DESC")
    List<StudentTag> selectByTagCodeWithDetail(@Param("tagCode") String tagCode);

    @Select("SELECT st.*, u.name AS student_name, u.username AS student_no, u.major, " +
            "c.course_name " +
            "FROM student_tag st " +
            "LEFT JOIN user u ON st.student_id = u.id " +
            "LEFT JOIN course c ON st.course_id = c.id " +
            "WHERE st.is_notified = 0 AND st.is_active = 1")
    List<StudentTag> selectUnnotifiedTags();
}
