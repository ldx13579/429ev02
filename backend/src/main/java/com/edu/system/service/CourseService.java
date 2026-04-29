package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.Course;
import com.edu.system.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    @Autowired
    private CourseMapper courseMapper;

    public List<Course> getAvailableCourses() {
        return courseMapper.selectCourseListWithTeacher();
    }

    public Page<Course> getCoursePage(int page, int size, String courseName, Long teacherId) {
        Page<Course> pageParam = new Page<>(page, size);
        QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
        
        if (courseName != null && !courseName.isEmpty()) {
            queryWrapper.like("course_name", courseName);
        }
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        queryWrapper.orderByDesc("create_time");
        
        return courseMapper.selectPage(pageParam, queryWrapper);
    }

    public Course getCourseById(Long id) {
        return courseMapper.selectByIdWithTeacher(id);
    }

    public boolean addCourse(Course course) {
        return courseMapper.insert(course) > 0;
    }

    public boolean updateCourse(Course course) {
        return courseMapper.updateById(course) > 0;
    }

    public boolean deleteCourse(Long id) {
        return courseMapper.deleteById(id) > 0;
    }

    public List<Course> getTeacherCourses(Long teacherId) {
        QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("teacher_id", teacherId).eq("status", 1);
        return courseMapper.selectList(queryWrapper);
    }
}
