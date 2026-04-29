package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.edu.system.entity.Course;
import com.edu.system.entity.SelectCourseConfig;
import com.edu.system.entity.StudentCourse;
import com.edu.system.mapper.CourseMapper;
import com.edu.system.mapper.SelectCourseConfigMapper;
import com.edu.system.mapper.StudentCourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentCourseService {

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private SelectCourseConfigMapper selectCourseConfigMapper;

    private SelectCourseConfig getCurrentConfig() {
        QueryWrapper<SelectCourseConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        return selectCourseConfigMapper.selectOne(queryWrapper);
    }

    public boolean isInSelectTime() {
        SelectCourseConfig config = getCurrentConfig();
        if (config == null) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(config.getStartTime()) && now.isBefore(config.getEndTime());
    }

    public boolean isInDropTime() {
        SelectCourseConfig config = getCurrentConfig();
        if (config == null) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (config.getDropEndTime() != null) {
            return now.isBefore(config.getDropEndTime());
        }
        return now.isBefore(config.getEndTime());
    }

    @Transactional
    public boolean selectCourse(Long studentId, Long courseId) {
        if (!isInSelectTime()) {
            throw new RuntimeException("不在选课时间范围内");
        }

        QueryWrapper<StudentCourse> existWrapper = new QueryWrapper<>();
        existWrapper.eq("student_id", studentId).eq("course_id", courseId).eq("status", 1);
        if (studentCourseMapper.selectOne(existWrapper) != null) {
            throw new RuntimeException("您已选择该课程");
        }

        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }

        if (course.getSelectedCount() >= course.getMaxStudents()) {
            throw new RuntimeException("课程人数已满，无法选课");
        }

        StudentCourse studentCourse = new StudentCourse();
        studentCourse.setStudentId(studentId);
        studentCourse.setCourseId(courseId);
        studentCourse.setSelectTime(LocalDateTime.now());
        studentCourse.setStatus(1);
        
        int result = studentCourseMapper.insert(studentCourse);
        
        if (result > 0) {
            UpdateWrapper<Course> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", courseId)
                    .setSql("selected_count = selected_count + 1");
            courseMapper.update(null, updateWrapper);
            return true;
        }
        
        return false;
    }

    @Transactional
    public boolean dropCourse(Long studentId, Long courseId) {
        if (!isInDropTime()) {
            throw new RuntimeException("已过退课截止时间，无法退课");
        }

        QueryWrapper<StudentCourse> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId).eq("course_id", courseId).eq("status", 1);
        StudentCourse exist = studentCourseMapper.selectOne(queryWrapper);
        
        if (exist == null) {
            throw new RuntimeException("您未选择该课程");
        }

        exist.setStatus(0);
        int result = studentCourseMapper.updateById(exist);
        
        if (result > 0) {
            UpdateWrapper<Course> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", courseId)
                    .setSql("selected_count = selected_count - 1");
            courseMapper.update(null, updateWrapper);
            return true;
        }
        
        return false;
    }

    public List<StudentCourse> getMyCourses(Long studentId) {
        return studentCourseMapper.selectByStudentIdWithCourse(studentId);
    }

    public List<StudentCourse> getCourseStudents(Long courseId) {
        return studentCourseMapper.selectByCourseIdWithStudent(courseId);
    }
}
