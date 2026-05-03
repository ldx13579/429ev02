package com.edu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.common.Result;
import com.edu.system.entity.Classroom;
import com.edu.system.entity.Course;
import com.edu.system.entity.CourseSwapApply;
import com.edu.system.entity.Evaluation;
import com.edu.system.entity.MakeupExam;
import com.edu.system.entity.MakeupExamStudent;
import com.edu.system.entity.Notification;
import com.edu.system.entity.Program;
import com.edu.system.entity.ProgramCourse;
import com.edu.system.entity.Schedule;
import com.edu.system.entity.ScheduleException;
import com.edu.system.entity.StudentTag;
import com.edu.system.entity.User;
import com.edu.system.entity.Warning;
import com.edu.system.mapper.NotificationMapper;
import com.edu.system.mapper.ScheduleExceptionMapper;
import com.edu.system.service.ClassroomService;
import com.edu.system.service.CourseService;
import com.edu.system.service.CourseSwapService;
import com.edu.system.service.EvaluationService;
import com.edu.system.service.MakeupExamService;
import com.edu.system.service.ProgramService;
import com.edu.system.service.ScheduleService;
import com.edu.system.service.StudentTagService;
import com.edu.system.service.UserService;
import com.edu.system.service.WarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private ClassroomService classroomService;

    @Autowired
    private ProgramService programService;

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private WarningService warningService;

    @Autowired
    private MakeupExamService makeupExamService;

    @Autowired
    private StudentTagService studentTagService;

    @Autowired
    private CourseSwapService courseSwapService;

    @Autowired
    private ScheduleExceptionMapper scheduleExceptionMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @GetMapping("/users")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String department) {
        Page<User> userPage = userService.getUserPage(page, size, name, role, department);
        return Result.success(userPage);
    }

    @GetMapping("/users/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    @PostMapping("/users")
    public Result<String> addUser(@RequestBody User user) {
        try {
            boolean result = userService.addUser(user);
            return result ? Result.success("用户添加成功") : Result.error("用户添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/users")
    public Result<String> updateUser(@RequestBody User user) {
        try {
            boolean result = userService.updateUser(user);
            return result ? Result.success("用户更新成功") : Result.error("用户更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        boolean result = userService.deleteUser(id);
        return result ? Result.success("用户删除成功") : Result.error("用户删除失败");
    }

    @PostMapping("/users/reset-password/{id}")
    public Result<String> resetPassword(@PathVariable Long id) {
        boolean result = userService.resetPassword(id);
        return result ? Result.success("密码重置成功") : Result.error("密码重置失败");
    }

    @GetMapping("/courses")
    public Result<Page<Course>> getCourseList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Long teacherId) {
        Page<Course> coursePage = courseService.getCoursePage(page, size, courseName, teacherId);
        return Result.success(coursePage);
    }

    @GetMapping("/courses/{id}")
    public Result<Course> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        return Result.success(course);
    }

    @PostMapping("/courses")
    public Result<String> addCourse(@RequestBody Course course) {
        try {
            boolean result = courseService.addCourse(course);
            return result ? Result.success("课程添加成功") : Result.error("课程添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/courses")
    public Result<String> updateCourse(@RequestBody Course course) {
        try {
            boolean result = courseService.updateCourse(course);
            return result ? Result.success("课程更新成功") : Result.error("课程更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/courses/{id}")
    public Result<String> deleteCourse(@PathVariable Long id) {
        boolean result = courseService.deleteCourse(id);
        return result ? Result.success("课程删除成功") : Result.error("课程删除失败");
    }

    @GetMapping("/schedules")
    public Result<Page<Schedule>> getScheduleList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Integer weekday) {
        Page<Schedule> schedulePage = scheduleService.getSchedulePage(page, size, teacherId, courseId, weekday);
        return Result.success(schedulePage);
    }

    @GetMapping("/schedules/{id}")
    public Result<Schedule> getScheduleById(@PathVariable Long id) {
        Schedule schedule = scheduleService.getScheduleById(id);
        return Result.success(schedule);
    }

    @PostMapping("/schedules")
    public Result<String> addSchedule(@RequestBody Schedule schedule) {
        try {
            boolean result = scheduleService.addSchedule(schedule);
            return result ? Result.success("排课成功") : Result.error("排课失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/schedules")
    public Result<String> updateSchedule(@RequestBody Schedule schedule) {
        try {
            boolean result = scheduleService.updateSchedule(schedule);
            return result ? Result.success("排课更新成功") : Result.error("排课更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/schedules/{id}")
    public Result<String> deleteSchedule(@PathVariable Long id) {
        boolean result = scheduleService.deleteSchedule(id);
        return result ? Result.success("排课删除成功") : Result.error("排课删除失败");
    }

    @PostMapping("/schedules/check-conflict")
    public Result<List<Schedule>> checkConflict(@RequestBody Schedule schedule) {
        List<Schedule> conflicts = scheduleService.checkConflict(schedule);
        return Result.success(conflicts);
    }

    @GetMapping("/teachers/all")
    public Result<List<User>> getAllTeachers() {
        List<User> teachers = scheduleService.getAllTeachers();
        return Result.success(teachers);
    }

    @GetMapping("/classrooms/all")
    public Result<List<Classroom>> getAllClassrooms() {
        List<Classroom> classrooms = scheduleService.getAllClassrooms();
        return Result.success(classrooms);
    }

    @GetMapping("/classrooms")
    public Result<Page<Classroom>> getClassroomList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String roomName,
            @RequestParam(required = false) String building,
            @RequestParam(required = false) String type) {
        Page<Classroom> classroomPage = classroomService.getClassroomPage(page, size, roomName, building, type);
        return Result.success(classroomPage);
    }

    @PostMapping("/classrooms")
    public Result<String> addClassroom(@RequestBody Classroom classroom) {
        try {
            boolean result = classroomService.addClassroom(classroom);
            return result ? Result.success("教室添加成功") : Result.error("教室添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/classrooms")
    public Result<String> updateClassroom(@RequestBody Classroom classroom) {
        boolean result = classroomService.updateClassroom(classroom);
        return result ? Result.success("教室更新成功") : Result.error("教室更新失败");
    }

    @DeleteMapping("/classrooms/{id}")
    public Result<String> deleteClassroom(@PathVariable Long id) {
        boolean result = classroomService.deleteClassroom(id);
        return result ? Result.success("教室删除成功") : Result.error("教室删除失败");
    }

    @GetMapping("/programs")
    public Result<Page<Program>> getProgramList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String grade) {
        Page<Program> programPage = programService.getProgramPage(page, size, major, grade);
        return Result.success(programPage);
    }

    @GetMapping("/programs/{id}")
    public Result<Program> getProgramById(@PathVariable Long id) {
        Program program = programService.getProgramById(id);
        return Result.success(program);
    }

    @PostMapping("/programs")
    public Result<String> addProgram(@RequestBody Program program) {
        try {
            boolean result = programService.addProgram(program);
            return result ? Result.success("培养方案添加成功") : Result.error("培养方案添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/programs")
    public Result<String> updateProgram(@RequestBody Program program) {
        try {
            boolean result = programService.updateProgram(program);
            return result ? Result.success("培养方案更新成功") : Result.error("培养方案更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/programs/{id}")
    public Result<String> deleteProgram(@PathVariable Long id) {
        boolean result = programService.deleteProgram(id);
        return result ? Result.success("培养方案删除成功") : Result.error("培养方案删除失败");
    }

    @GetMapping("/programs/{id}/courses")
    public Result<List<ProgramCourse>> getProgramCourses(@PathVariable Long id) {
        List<ProgramCourse> courses = programService.getProgramCourses(id);
        return Result.success(courses);
    }

    @PostMapping("/programs/courses")
    public Result<String> addProgramCourse(@RequestBody ProgramCourse programCourse) {
        try {
            boolean result = programService.addProgramCourse(programCourse);
            return result ? Result.success("课程添加成功") : Result.error("课程添加失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/programs/courses/{id}")
    public Result<String> deleteProgramCourse(@PathVariable Long id) {
        boolean result = programService.deleteProgramCourse(id);
        return result ? Result.success("课程删除成功") : Result.error("课程删除失败");
    }

    @GetMapping("/evaluations")
    public Result<Page<Evaluation>> getEvaluationList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String semester) {
        Page<Evaluation> evaluationPage = evaluationService.getEvaluationPage(page, size, teacherId, courseId, semester);
        return Result.success(evaluationPage);
    }

    @GetMapping("/evaluations/teacher/{teacherId}")
    public Result<Map<String, Object>> getTeacherEvaluations(@PathVariable Long teacherId) {
        List<Evaluation> evaluations = evaluationService.getEvaluationsByTeacher(teacherId);
        Double avgScore = evaluationService.getTeacherAvgScore(teacherId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("evaluations", evaluations);
        result.put("avgScore", avgScore != null ? avgScore : 0.0);
        return Result.success(result);
    }

    @GetMapping("/warnings")
    public Result<Page<Warning>> getWarningList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String warningType,
            @RequestParam(required = false) Integer isRead) {
        Page<Warning> warningPage = warningService.getWarningPage(page, size, studentId, warningType, isRead);
        return Result.success(warningPage);
    }

    @PostMapping("/warnings/check-all")
    public Result<String> runAutomaticWarningCheck() {
        warningService.runAutomaticWarningCheck();
        return Result.success("自动预警检查完成");
    }

    @GetMapping("/makeup/failed-list")
    public Result<List<Map<String, Object>>> getFailedCoursesList() {
        List<Map<String, Object>> failedList = makeupExamService.getFailedCoursesList();
        return Result.success(failedList);
    }

    @PostMapping("/makeup/auto-generate")
    public Result<Map<String, Object>> autoGenerateMakeupExams() {
        Map<String, Object> result = makeupExamService.autoGenerateMakeupExams();
        return Result.success(result);
    }

    @GetMapping("/makeup/exams")
    public Result<List<MakeupExam>> getAllMakeupExams() {
        List<MakeupExam> exams = makeupExamService.getAllMakeupExams();
        return Result.success(exams);
    }

    @GetMapping("/makeup/exams/page")
    public Result<Page<MakeupExam>> getMakeupExamPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long courseId) {
        Page<MakeupExam> examPage = makeupExamService.getMakeupExamPage(page, size, courseId);
        return Result.success(examPage);
    }

    @GetMapping("/makeup/exams/{courseId}")
    public Result<List<MakeupExam>> getMakeupExamsByCourse(@PathVariable Long courseId) {
        List<MakeupExam> exams = makeupExamService.getMakeupExamsByCourse(courseId);
        return Result.success(exams);
    }

    @GetMapping("/makeup/students/{makeupExamId}")
    public Result<List<MakeupExamStudent>> getMakeupStudents(@PathVariable Long makeupExamId) {
        List<MakeupExamStudent> students = makeupExamService.getMakeupStudents(makeupExamId);
        return Result.success(students);
    }

    @PutMapping("/makeup/score/{makeupExamStudentId}")
    public Result<String> updateMakeupExamScore(
            @PathVariable Long makeupExamStudentId,
            @RequestParam java.math.BigDecimal makeupScore) {
        boolean result = makeupExamService.updateMakeupExamScore(makeupExamStudentId, makeupScore);
        return result ? Result.success("成绩更新成功") : Result.error("成绩更新失败");
    }

    @DeleteMapping("/makeup/exams/{makeupExamId}")
    public Result<String> cancelMakeupExam(@PathVariable Long makeupExamId) {
        boolean result = makeupExamService.cancelMakeupExam(makeupExamId);
        return result ? Result.success("补考已取消") : Result.error("操作失败");
    }

    @GetMapping("/student-tags")
    public Result<Page<StudentTag>> getStudentTagPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String tagCode,
            @RequestParam(required = false) Integer isActive) {
        Page<StudentTag> tagPage = studentTagService.getTagPage(page, size, studentId, courseId, tagCode, isActive);
        return Result.success(tagPage);
    }

    @GetMapping("/student-tags/student/{studentId}")
    public Result<List<StudentTag>> getTagsByStudent(@PathVariable Long studentId) {
        List<StudentTag> tags = studentTagService.getTagsByStudent(studentId);
        return Result.success(tags);
    }

    @GetMapping("/student-tags/course/{courseId}")
    public Result<List<StudentTag>> getTagsByCourse(@PathVariable Long courseId) {
        List<StudentTag> tags = studentTagService.getTagsByCourse(courseId);
        return Result.success(tags);
    }

    @PostMapping("/student-tags/check-all")
    public Result<String> checkAndCreateTags() {
        studentTagService.checkAndCreateTags();
        return Result.success("学困生标签检查完成");
    }

    @PutMapping("/student-tags/dismiss/{tagId}")
    public Result<String> dismissTag(@PathVariable Long tagId) {
        boolean result = studentTagService.dismissTag(tagId);
        return result ? Result.success("标签已解除") : Result.error("操作失败");
    }

    @GetMapping("/course-swap/pending")
    public Result<List<CourseSwapApply>> getPendingApplies() {
        List<CourseSwapApply> applies = courseSwapService.getPendingApplies();
        return Result.success(applies);
    }

    @GetMapping("/course-swap")
    public Result<Page<CourseSwapApply>> getApplyPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Integer status) {
        Page<CourseSwapApply> applyPage = courseSwapService.getApplyPage(page, size, teacherId, status);
        return Result.success(applyPage);
    }

    @GetMapping("/course-swap/{applyId}")
    public Result<CourseSwapApply> getApplyById(@PathVariable Long applyId) {
        CourseSwapApply apply = courseSwapService.getApplyById(applyId);
        return Result.success(apply);
    }

    @PostMapping("/course-swap/approve/{applyId}")
    public Result<CourseSwapApply> approveApply(
            @PathVariable Long applyId,
            @RequestParam(required = false) String reviewComment) {
        try {
            CourseSwapApply apply = courseSwapService.approveApply(applyId, null, reviewComment);
            return Result.success(apply);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/course-swap/reject/{applyId}")
    public Result<CourseSwapApply> rejectApply(
            @PathVariable Long applyId,
            @RequestParam(required = false) String reviewComment) {
        try {
            CourseSwapApply apply = courseSwapService.rejectApply(applyId, null, reviewComment);
            return Result.success(apply);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/course-swap/available-classrooms")
    public Result<List<Classroom>> getAvailableClassrooms(
            @RequestParam(required = false) Integer weekday,
            @RequestParam(required = false) Integer startSection,
            @RequestParam(required = false) Integer endSection,
            @RequestParam(required = false) Long excludeScheduleId) {
        List<Classroom> classrooms = courseSwapService.getAvailableClassrooms(weekday, startSection, endSection, excludeScheduleId);
        return Result.success(classrooms);
    }

    @GetMapping("/course-swap/statistics")
    public Result<Map<String, Object>> getApplyStatistics() {
        Map<String, Object> stats = courseSwapService.getApplyStatistics(null);
        return Result.success(stats);
    }

    @GetMapping("/schedule-exceptions")
    public Result<List<ScheduleException>> getAllScheduleExceptions(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Integer status) {
        List<ScheduleException> exceptions;
        if (teacherId != null) {
            exceptions = courseSwapService.getScheduleExceptionsByTeacher(teacherId);
        } else {
            exceptions = scheduleExceptionMapper.selectList(null);
        }
        return Result.success(exceptions);
    }

    @GetMapping("/schedule-exceptions/{id}")
    public Result<ScheduleException> getScheduleExceptionById(@PathVariable Long id) {
        ScheduleException exception = scheduleExceptionMapper.selectById(id);
        return Result.success(exception);
    }

    @GetMapping("/notifications")
    public Result<List<Notification>> getAllNotifications(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String notificationType,
            @RequestParam(required = false) Integer isRead) {
        List<Notification> notifications;
        if (teacherId != null) {
            notifications = notificationMapper.selectByTeacherIdWithDetail(teacherId);
        } else {
            notifications = notificationMapper.selectList(null);
        }
        return Result.success(notifications);
    }

    @GetMapping("/notifications/statistics")
    public Result<Map<String, Object>> getNotificationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        Long total = notificationMapper.selectCount(null);
        Long unread = notificationMapper.countUnreadByTeacherId(null);
        
        stats.put("total", total);
        stats.put("unread", unread);
        return Result.success(stats);
    }

    @PostMapping("/notifications/read/{id}")
    public Result<String> markNotificationAsRead(@PathVariable Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            return Result.error("通知不存在");
        }
        
        notification.setIsRead(1);
        notification.setReadTime(LocalDateTime.now());
        notificationMapper.updateById(notification);
        
        return Result.success("标记已读成功");
    }

    @DeleteMapping("/notifications/{id}")
    public Result<String> deleteNotification(@PathVariable Long id) {
        int result = notificationMapper.deleteById(id);
        return result > 0 ? Result.success("删除成功") : Result.error("删除失败");
    }
}
