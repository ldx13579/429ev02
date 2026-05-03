package com.edu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.common.Result;
import com.edu.system.entity.Course;
import com.edu.system.entity.Evaluation;
import com.edu.system.entity.Grade;
import com.edu.system.entity.MakeupExamStudent;
import com.edu.system.entity.StudentCourse;
import com.edu.system.entity.StudentTag;
import com.edu.system.entity.Warning;
import com.edu.system.service.CourseService;
import com.edu.system.service.EvaluationService;
import com.edu.system.service.GradeService;
import com.edu.system.service.MakeupExamService;
import com.edu.system.service.StudentCourseService;
import com.edu.system.service.StudentTagService;
import com.edu.system.service.WarningService;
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

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private WarningService warningService;

    @Autowired
    private MakeupExamService makeupExamService;

    @Autowired
    private StudentTagService studentTagService;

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

    @GetMapping("/evaluation/evaluable-courses")
    public Result<List<StudentCourse>> getEvaluableCourses() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        List<StudentCourse> courses = evaluationService.getEvaluableCourses(studentId);
        return Result.success(courses);
    }

    @GetMapping("/evaluation/my-evaluations")
    public Result<List<Evaluation>> getMyEvaluations() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        List<Evaluation> evaluations = evaluationService.getEvaluationsByStudent(studentId);
        return Result.success(evaluations);
    }

    @PostMapping("/evaluation/submit")
    public Result<String> submitEvaluation(@RequestBody Evaluation evaluation) {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        try {
            boolean result = evaluationService.submitEvaluation(evaluation, studentId);
            return result ? Result.success("评价提交成功") : Result.error("评价提交失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/warning/list")
    public Result<List<Warning>> getMyWarnings() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        List<Warning> warnings = warningService.getWarningsByStudent(studentId);
        return Result.success(warnings);
    }

    @GetMapping("/warning/unread-count")
    public Result<Long> getUnreadCount() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        Long count = warningService.getUnreadCount(studentId);
        return Result.success(count);
    }

    @PostMapping("/warning/read/{id}")
    public Result<String> markAsRead(@PathVariable Long id) {
        boolean result = warningService.markAsRead(id);
        return result ? Result.success("标记已读成功") : Result.error("标记已读失败");
    }

    @PostMapping("/warning/read-all")
    public Result<String> markAllAsRead() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        boolean result = warningService.markAllAsRead(studentId);
        return result ? Result.success("全部标记已读成功") : Result.error("标记已读失败");
    }

    @PostMapping("/warning/dismiss/{id}")
    public Result<String> dismissWarning(@PathVariable Long id) {
        boolean result = warningService.dismissWarning(id);
        return result ? Result.success("预警已解除") : Result.error("操作失败");
    }

    @GetMapping("/makeup/my-exams")
    public Result<List<MakeupExamStudent>> getMyMakeupExams() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        
        List<MakeupExamStudent> makeupExams = makeupExamService.getStudentMakeups(studentId);
        return Result.success(makeupExams);
    }

    @GetMapping("/student-tags/my-tags")
    public Result<List<StudentTag>> getMyTags() {
        Long studentId = getCurrentUserId();
        if (studentId == null) {
            return Result.error("用户未登录");
        }
        
        List<StudentTag> tags = studentTagService.getTagsByStudent(studentId);
        return Result.success(tags);
    }
}
