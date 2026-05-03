package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.Grade;
import com.edu.system.entity.User;
import com.edu.system.entity.Warning;
import com.edu.system.mapper.AttendanceMapper;
import com.edu.system.mapper.GradeMapper;
import com.edu.system.mapper.UserMapper;
import com.edu.system.mapper.WarningMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WarningService {

    private static final Logger logger = LoggerFactory.getLogger(WarningService.class);

    @Autowired
    private WarningMapper warningMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private com.edu.system.mapper.CourseMapper courseMapper;

    private static final int MAX_FAILED_COURSES = 3;
    private static final int MAX_ABSENT_COUNT = 10;
    private static final double MIN_CREDIT_RATIO = 0.5;

    public List<Warning> getWarningsByStudent(Long studentId) {
        return warningMapper.selectByStudentIdWithDetail(studentId);
    }

    public Long getUnreadCount(Long studentId) {
        return warningMapper.countUnreadByStudentId(studentId);
    }

    public Page<Warning> getWarningPage(int page, int size, Long studentId, String warningType, Integer isRead) {
        Page<Warning> pageParam = new Page<>(page, size);
        QueryWrapper<Warning> queryWrapper = new QueryWrapper<>();
        
        if (studentId != null) {
            queryWrapper.eq("student_id", studentId);
        }
        if (warningType != null && !warningType.isEmpty()) {
            queryWrapper.eq("warning_type", warningType);
        }
        if (isRead != null) {
            queryWrapper.eq("is_read", isRead);
        }
        queryWrapper.eq("status", 1).orderByDesc("create_time");
        
        return warningMapper.selectPage(pageParam, queryWrapper);
    }

    @Transactional
    public boolean markAsRead(Long id) {
        Warning warning = new Warning();
        warning.setId(id);
        warning.setIsRead(1);
        warning.setReadTime(LocalDateTime.now());
        return warningMapper.updateById(warning) > 0;
    }

    @Transactional
    public boolean markAllAsRead(Long studentId) {
        UpdateWrapper<Warning> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("student_id", studentId)
                    .eq("is_read", 0)
                    .set("is_read", 1)
                    .set("read_time", LocalDateTime.now());
        return warningMapper.update(null, updateWrapper) > 0;
    }

    @Transactional
    public boolean dismissWarning(Long id) {
        Warning warning = new Warning();
        warning.setId(id);
        warning.setStatus(0);
        return warningMapper.updateById(warning) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    public void checkAndSendGradeWarning(Long studentId) {
        List<Grade> grades = gradeMapper.selectByStudentIdWithCourse(studentId);
        
        long failedCount = grades.stream()
                .filter(g -> g.getIsPassed() != null && g.getIsPassed() == 0)
                .count();
        
        if (failedCount >= MAX_FAILED_COURSES) {
            String level = failedCount >= 5 ? "URGENT" : (failedCount >= 4 ? "IMPORTANT" : "NORMAL");
            
            Warning warning = new Warning();
            warning.setStudentId(studentId);
            warning.setWarningType("GRADE");
            warning.setWarningLevel(level);
            warning.setTitle("挂科预警");
            warning.setContent("您已有 " + failedCount + " 门课程不及格，请及时关注并参加补考或重修。");
            warning.setRelatedValue(String.valueOf(failedCount));
            warning.setIsRead(0);
            warning.setStatus(1);
            warning.setCreateTime(LocalDateTime.now());
            
            if (!warningExists(studentId, "GRADE", String.valueOf(failedCount))) {
                warningMapper.insert(warning);
                logger.info("已为学生ID: {} 发送挂科预警，挂科数: {}", studentId, failedCount);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void checkAndSendAttendanceWarning(Long studentId) {
        QueryWrapper<com.edu.system.entity.Attendance> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId)
                   .eq("status", "ABSENT");
        long absentCount = attendanceMapper.selectCount(queryWrapper);
        
        if (absentCount >= MAX_ABSENT_COUNT) {
            String level = absentCount >= 20 ? "URGENT" : (absentCount >= 15 ? "IMPORTANT" : "NORMAL");
            
            Warning warning = new Warning();
            warning.setStudentId(studentId);
            warning.setWarningType("ATTENDANCE");
            warning.setWarningLevel(level);
            warning.setTitle("缺勤预警");
            warning.setContent("您本学期已累计缺勤 " + absentCount + " 次，请遵守课堂纪律，否则可能影响成绩评定。");
            warning.setRelatedValue(String.valueOf(absentCount));
            warning.setIsRead(0);
            warning.setStatus(1);
            warning.setCreateTime(LocalDateTime.now());
            
            if (!warningExists(studentId, "ATTENDANCE", String.valueOf(absentCount))) {
                warningMapper.insert(warning);
                logger.info("已为学生ID: {} 发送缺勤预警，缺勤数: {}", studentId, absentCount);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void checkAndSendCreditWarning(Long studentId) {
        User student = userMapper.selectById(studentId);
        if (student == null || student.getMajor() == null) {
            return;
        }

        List<Grade> grades = gradeMapper.selectByStudentIdWithCourse(studentId);
        
        BigDecimal earnedCredits = grades.stream()
                .filter(g -> g.getIsPassed() != null && g.getIsPassed() == 1)
                .map(Grade::getCredits)
                .filter(c -> c != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal requiredCredits = new BigDecimal("100");
        
        if (earnedCredits.compareTo(requiredCredits.multiply(new BigDecimal(MIN_CREDIT_RATIO))) < 0) {
            double ratio = earnedCredits.doubleValue() / requiredCredits.doubleValue() * 100;
            String level = ratio < 30 ? "URGENT" : (ratio < 40 ? "IMPORTANT" : "NORMAL");
            
            Warning warning = new Warning();
            warning.setStudentId(studentId);
            warning.setWarningType("CREDIT");
            warning.setWarningLevel(level);
            warning.setTitle("学分预警");
            warning.setContent("您当前已获得 " + earnedCredits + " 学分，占毕业要求的 " + String.format("%.1f", ratio) + "%。请合理安排学习计划，确保按时完成学业。");
            warning.setRelatedValue(earnedCredits + "/" + requiredCredits);
            warning.setIsRead(0);
            warning.setStatus(1);
            warning.setCreateTime(LocalDateTime.now());
            
            if (!warningExists(studentId, "CREDIT", earnedCredits.toString())) {
                warningMapper.insert(warning);
                logger.info("已为学生ID: {} 发送学分预警，已获学分: {}", studentId, earnedCredits);
            }
        }
    }

    private boolean warningExists(Long studentId, String warningType, String relatedValue) {
        QueryWrapper<Warning> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId)
                   .eq("warning_type", warningType)
                   .eq("related_value", relatedValue)
                   .eq("status", 1);
        return warningMapper.selectCount(queryWrapper) > 0;
    }

    public void runAutomaticWarningCheck() {
        QueryWrapper<User> studentQuery = new QueryWrapper<>();
        studentQuery.eq("role", "STUDENT").eq("status", 1);
        List<User> students = userMapper.selectList(studentQuery);
        
        logger.info("开始自动预警检查，共 {} 个学生需要检查", students.size());
        int successCount = 0;
        int failCount = 0;
        
        for (User student : students) {
            try {
                checkAndSendGradeWarning(student.getId());
                checkAndSendAttendanceWarning(student.getId());
                checkAndSendCreditWarning(student.getId());
                successCount++;
            } catch (Exception e) {
                failCount++;
                logger.error("学生ID: {} 预警检查失败: {}", student.getId(), e.getMessage(), e);
            }
        }
        
        logger.info("自动预警检查完成，成功: {}, 失败: {}", successCount, failCount);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> getCourseStatisticsForTeacher(Long teacherId) {
        Map<String, Object> result = new java.util.HashMap<>();
        
        QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
        courseWrapper.eq("teacher_id", teacherId).eq("status", 1);
        List<Course> courses = courseMapper.selectList(courseWrapper);
        
        List<Map<String, Object>> courseStats = new java.util.ArrayList<>();
        int totalFailedCount = 0;
        int totalAbsentCount = 0;
        
        for (Course course : courses) {
            Map<String, Object> courseStat = new java.util.HashMap<>();
            courseStat.put("courseId", course.getId());
            courseStat.put("courseCode", course.getCourseCode());
            courseStat.put("courseName", course.getCourseName());
            courseStat.put("credits", course.getCredits());
            
            QueryWrapper<Grade> gradeWrapper = new QueryWrapper<>();
            gradeWrapper.eq("course_id", course.getId())
                       .eq("is_passed", 0)
                       .eq("status", 2);
            long failedCount = gradeMapper.selectCount(gradeWrapper);
            courseStat.put("failedCount", failedCount);
            totalFailedCount += failedCount;
            
            QueryWrapper<Grade> totalGradeWrapper = new QueryWrapper<>();
            totalGradeWrapper.eq("course_id", course.getId()).eq("status", 2);
            long totalStudentCount = gradeMapper.selectCount(totalGradeWrapper);
            courseStat.put("totalStudentCount", totalStudentCount);
            
            QueryWrapper<com.edu.system.entity.Attendance> absentWrapper = new QueryWrapper<>();
            absentWrapper.eq("course_id", course.getId())
                        .eq("status", "ABSENT");
            long absentCount = attendanceMapper.selectCount(absentWrapper);
            courseStat.put("absentCount", absentCount);
            totalAbsentCount += absentCount;
            
            courseStats.add(courseStat);
        }
        
        result.put("courseStats", courseStats);
        result.put("totalFailedCount", totalFailedCount);
        result.put("totalAbsentCount", totalAbsentCount);
        
        return result;
    }
}
