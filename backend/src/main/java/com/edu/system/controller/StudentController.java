package com.edu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.common.Result;
import com.edu.system.entity.Course;
import com.edu.system.entity.Grade;
import com.edu.system.entity.StudentCourse;
import com.edu.system.service.CourseService;
import com.edu.system.service.GradeService;
import com.edu.system.service.StudentCourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentCourseService studentCourseService;

    @Autowired
    private GradeService gradeService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getDetails() instanceof Long) {
            return (Long) authentication.getDetails();
        }
        return null;
    }

    @GetMapping("/courses")
    public Result<List<Course>> getAvailableCourses() {
        List<Course> courses = courseService.getAvailableCourses();
        return Result.success(courses);
    }

    @GetMapping("/select-time-status")
    public Result<Map<String, Object>> getSelectTimeStatus() {
        boolean inTime = studentCourseService.isInSelectTime();
        Map<String, Object> result = new HashMap<>();
        result.put("inSelectTime", inTime);
        return Result.success(result);
    }

    @PostMapping("/select-course/{courseId}")
    public Result<String> selectCourse(@PathVariable Long courseId) {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        
        try {
            boolean result = studentCourseService.selectCourse(studentId, courseId);
            return result ? Result.success("选课成功") : Result.error("选课失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/drop-course/{courseId}")
    public Result<String> dropCourse(@PathVariable Long courseId) {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        
        try {
            boolean result = studentCourseService.dropCourse(studentId, courseId);
            return result ? Result.success("退课成功") : Result.error("退课失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-courses")
    public Result<List<StudentCourse>> getMyCourses() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        
        List<StudentCourse> courses = studentCourseService.getMyCourses(studentId);
        return Result.success(courses);
    }

    @GetMapping("/grades")
    public Result<Map<String, Object>> getMyGrades() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        
        List<Grade> grades = gradeService.getStudentGrades(studentId);
        BigDecimal gpa = gradeService.calculateGPA(studentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("grades", grades);
        result.put("gpa", gpa);
        
        return Result.success(result);
    }

    @GetMapping("/course-list")
    public Result<Page<Course>> getCourseList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String courseName) {
        Page<Course> coursePage = courseService.getCoursePage(page, size, courseName, null);
        return Result.success(coursePage);
    }
}
