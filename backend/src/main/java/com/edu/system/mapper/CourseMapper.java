package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    @Select("SELECT c.*, u.name AS teacher_name FROM course c LEFT JOIN user u ON c.teacher_id = u.id WHERE c.status = 1")
    List<Course> selectCourseListWithTeacher();

    @Select("SELECT c.*, u.name AS teacher_name FROM course c LEFT JOIN user u ON c.teacher_id = u.id WHERE c.id = #{id}")
    Course selectByIdWithTeacher(@Param("id") Long id);
}
