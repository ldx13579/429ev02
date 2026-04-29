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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WarningService {

    @Autowired
    private WarningMapper warningMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private UserMapper userMapper;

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

    @Transactional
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
            }
        }
    }

    @Transactional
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
            }
        }
    }

    @Transactional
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

    @Transactional
    public void runAutomaticWarningCheck() {
        QueryWrapper<User> studentQuery = new QueryWrapper<>();
        studentQuery.eq("role", "STUDENT").eq("status", 1);
        List<User> students = userMapper.selectList(studentQuery);
        
        for (User student : students) {
            checkAndSendGradeWarning(student.getId());
            checkAndSendAttendanceWarning(student.getId());
            checkAndSendCreditWarning(student.getId());
        }
    }
}
