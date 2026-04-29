package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.Program;
import com.edu.system.entity.ProgramCourse;
import com.edu.system.mapper.ProgramCourseMapper;
import com.edu.system.mapper.ProgramMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProgramService {

    @Autowired
    private ProgramMapper programMapper;

    @Autowired
    private ProgramCourseMapper programCourseMapper;

    public Page<Program> getProgramPage(int page, int size, String major, String grade) {
        Page<Program> pageParam = new Page<>(page, size);
        QueryWrapper<Program> queryWrapper = new QueryWrapper<>();
        
        if (major != null && !major.isEmpty()) {
            queryWrapper.like("major", major);
        }
        if (grade != null && !grade.isEmpty()) {
            queryWrapper.eq("grade", grade);
        }
        queryWrapper.orderByDesc("create_time");
        
        return programMapper.selectPage(pageParam, queryWrapper);
    }

    public Program getProgramById(Long id) {
        return programMapper.selectById(id);
    }

    public Program getProgramByMajorAndGrade(String major, String grade) {
        QueryWrapper<Program> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("major", major).eq("grade", grade).eq("status", 1);
        return programMapper.selectOne(queryWrapper);
    }

    @Transactional
    public boolean addProgram(Program program) {
        program.setStatus(1);
        return programMapper.insert(program) > 0;
    }

    @Transactional
    public boolean updateProgram(Program program) {
        return programMapper.updateById(program) > 0;
    }

    @Transactional
    public boolean deleteProgram(Long id) {
        QueryWrapper<ProgramCourse> courseWrapper = new QueryWrapper<>();
        courseWrapper.eq("program_id", id);
        programCourseMapper.delete(courseWrapper);
        
        return programMapper.deleteById(id) > 0;
    }

    public List<ProgramCourse> getProgramCourses(Long programId) {
        return programCourseMapper.selectByProgramIdWithCourse(programId);
    }

    @Transactional
    public boolean addProgramCourse(ProgramCourse programCourse) {
        QueryWrapper<ProgramCourse> existWrapper = new QueryWrapper<>();
        existWrapper.eq("program_id", programCourse.getProgramId())
                   .eq("course_id", programCourse.getCourseId());
        if (programCourseMapper.selectOne(existWrapper) != null) {
            throw new RuntimeException("该课程已在培养方案中");
        }
        return programCourseMapper.insert(programCourse) > 0;
    }

    @Transactional
    public boolean deleteProgramCourse(Long id) {
        return programCourseMapper.deleteById(id) > 0;
    }

    @Transactional
    public boolean updateProgramCourseOrder(Long id, Integer sortOrder) {
        ProgramCourse pc = new ProgramCourse();
        pc.setId(id);
        pc.setSortOrder(sortOrder);
        return programCourseMapper.updateById(pc) > 0;
    }
}
