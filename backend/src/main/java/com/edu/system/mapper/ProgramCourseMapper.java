package com.edu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.system.entity.ProgramCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProgramCourseMapper extends BaseMapper<ProgramCourse> {

    @Select("SELECT pc.*, c.course_code, c.course_name, c.credits, u.name AS teacher_name " +
            "FROM program_course pc " +
            "LEFT JOIN course c ON pc.course_id = c.id " +
            "LEFT JOIN user u ON c.teacher_id = u.id " +
            "WHERE pc.program_id = #{programId} " +
            "ORDER BY pc.sort_order, pc.id")
    List<ProgramCourse> selectByProgramIdWithCourse(@Param("programId") Long programId);
}
