package com.edu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.common.Result;
import com.edu.system.dto.AttendanceDTO;
import com.edu.system.dto.GradeDTO;
import com.edu.system.entity.Attendance;
import com.edu.system.entity.Course;
import com.edu.system.entity.Evaluation;
import com.edu.system.entity.Grade;
import com.edu.system.entity.Schedule;
import com.edu.system.entity.StudentCourse;
import com.edu.system.service.AttendanceService;
import com.edu.system.service.CourseService;
import com.edu.system.service.EvaluationService;
import com.edu.system.service.GradeService;
import com.edu.system.service.ScheduleService;
import com.edu.system.service.WarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private GradeService gradeService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private WarningService warningService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getDetails() instanceof Long) {
            return (Long) authentication.getDetails();
        }
        return null;
    }

    @GetMapping("/my-courses")
    public Result<List<Course>> getMyCourses() {
        Long teacherId = getCurrentUserId();
        if (teacherId == null) {
            return Result.error("用户未登录");
        }
        
        List<Course> courses = courseService.getTeacherCourses(teacherId);
        return Result.success(courses);
    }

    @GetMapping("/my-schedules")
    public Result<List<Schedule>> getMySchedules() {
        Long teacherId = getCurrentUserId();
        if (teacherId == null) {
            return Result.error("用户未登录");
        }
        
        List<Schedule> schedules = scheduleService.getTeacherSchedules(teacherId);
        return Result.success(schedules);
    }

    @GetMapping("/course-students/{courseId}")
    public Result<List<StudentCourse>> getCourseStudents(@PathVariable Long courseId) {
        List<StudentCourse> students = gradeService.getCourseStudentsWithoutGrade(courseId);
        return Result.success(students);
    }

    @PostMapping("/grade/save")
    public Result<String> saveGrade(@RequestBody GradeDTO gradeDTO) {
        Long teacherId = getCurrentUserId();
        try {
            boolean result = gradeService.saveGrade(gradeDTO, teacherId);
            return result ? Result.success("成绩保存成功") : Result.error("成绩保存失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/grade/submit/{courseId}")
    public Result<String> submitGrades(@PathVariable Long courseId) {
        Long teacherId = getCurrentUserId();
        try {
            boolean result = gradeService.submitGrades(courseId, teacherId);
            return result ? Result.success("成绩提交成功") : Result.error("成绩提交失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/grade/course/{courseId}")
    public Result<List<Grade>> getCourseGrades(@PathVariable Long courseId) {
        List<Grade> grades = gradeService.getCourseGrades(courseId);
        return Result.success(grades);
    }

    @GetMapping("/attendance/students/{courseId}")
    public Result<List<StudentCourse>> getStudentsForAttendance(@PathVariable Long courseId) {
        List<StudentCourse> students = attendanceService.getStudentsForAttendance(courseId);
        return Result.success(students);
    }

    @PostMapping("/attendance/save")
    public Result<String> saveAttendance(@RequestBody AttendanceDTO attendanceDTO) {
        Long teacherId = getCurrentUserId();
        try {
            boolean result = attendanceService.saveAttendance(attendanceDTO, teacherId);
            return result ? Result.success("考勤记录保存成功") : Result.error("考勤记录保存失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/attendance/batch-save")
    public Result<String> batchSaveAttendance(@RequestBody List<AttendanceDTO> attendanceList) {
        Long teacherId = getCurrentUserId();
        try {
            boolean result = attendanceService.batchSaveAttendance(attendanceList, teacherId);
            return result ? Result.success("批量考勤保存成功") : Result.error("批量考勤保存失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/attendance/list")
    public Result<Page<Attendance>> getAttendanceList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String status) {
        
        Page<Attendance> attendancePage = attendanceService.getAttendancePage(
                page, size, courseId, studentId, startDate, endDate, status);
        return Result.success(attendancePage);
    }

    @GetMapping("/attendance/statistics")
    public Result<Map<String, Object>> getAttendanceStatistics(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId) {
        Map<String, Object> statistics = attendanceService.getAttendanceStatistics(courseId, studentId);
        return Result.success(statistics);
    }

    @GetMapping("/attendance/by-schedule-date")
    public Result<List<Attendance>> getAttendanceByScheduleAndDate(
            @RequestParam Long scheduleId,
            @RequestParam LocalDate attendanceDate) {
        List<Attendance> attendances = attendanceService.getAttendanceByScheduleAndDate(scheduleId, attendanceDate);
        return Result.success(attendances);
    }

    @GetMapping("/evaluations/my-evaluations")
    public Result<Map<String, Object>> getMyEvaluations() {
        Long teacherId = getCurrentUserId();
        if (teacherId == null) {
            return Result.error("用户未登录");
        }
        
        List<Evaluation> evaluations = evaluationService.getEvaluationsByTeacher(teacherId);
        Double avgScore = evaluationService.getTeacherAvgScore(teacherId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("evaluations", evaluations);
        result.put("avgScore", avgScore != null ? avgScore : 0.0);
        return Result.success(result);
    }

    @GetMapping("/statistics/course")
    public Result<Map<String, Object>> getCourseStatistics() {
        Long teacherId = getCurrentUserId();
        if (teacherId == null) {
            return Result.error("用户未登录");
        }
        
        Map<String, Object> statistics = warningService.getCourseStatisticsForTeacher(teacherId);
        return Result.success(statistics);
    }
}
