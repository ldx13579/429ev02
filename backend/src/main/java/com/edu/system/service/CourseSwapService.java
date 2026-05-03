package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.*;
import com.edu.system.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class CourseSwapService {

    private static final Logger logger = LoggerFactory.getLogger(CourseSwapService.class);

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_REJECTED = 2;
    public static final int STATUS_CANCELLED = 3;

    public static final String EXCEPTION_TYPE_SWAP = "SWAP";
    public static final String EXCEPTION_TYPE_CANCEL = "CANCEL";

    @Autowired
    private CourseSwapApplyMapper courseSwapApplyMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private ClassroomMapper classroomMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ScheduleExceptionMapper scheduleExceptionMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    public List<CourseSwapApply> getPendingApplies() {
        return courseSwapApplyMapper.selectByStatusWithDetail(STATUS_PENDING);
    }

    public List<CourseSwapApply> getTeacherApplies(Long teacherId) {
        return courseSwapApplyMapper.selectByTeacherIdWithDetail(teacherId);
    }

    public Page<CourseSwapApply> getApplyPage(int page, int size, Long teacherId, Integer status) {
        Page<CourseSwapApply> pageParam = new Page<>(page, size);
        QueryWrapper<CourseSwapApply> queryWrapper = new QueryWrapper<>();
        
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("apply_time");
        
        return courseSwapApplyMapper.selectPage(pageParam, queryWrapper);
    }

    public CourseSwapApply getApplyById(Long applyId) {
        return courseSwapApplyMapper.selectById(applyId);
    }

    public List<ScheduleException> getScheduleExceptionsByTeacher(Long teacherId) {
        return scheduleExceptionMapper.selectByTeacherIdWithDetail(teacherId);
    }

    public List<ScheduleException> getScheduleExceptionsByApply(Long applyId) {
        return scheduleExceptionMapper.selectByApplyIdWithDetail(applyId);
    }

    public List<ScheduleException> getScheduleExceptionsByOriginalSchedule(Long scheduleId) {
        return scheduleExceptionMapper.selectByOriginalScheduleIdWithDetail(scheduleId);
    }

    @Transactional
    public CourseSwapApply submitApply(CourseSwapApply apply, Long applicantId) {
        Schedule originalSchedule = scheduleMapper.selectById(apply.getOriginalScheduleId());
        if (originalSchedule == null) {
            throw new RuntimeException("原排课不存在");
        }
        
        if (!originalSchedule.getTeacherId().equals(apply.getTeacherId())) {
            throw new RuntimeException("您不是该课程的任课教师，无法申请调课");
        }
        
        if (apply.getStartWeek() == null) {
            apply.setStartWeek(1);
        }
        if (apply.getEndWeek() == null) {
            apply.setEndWeek(20);
        }
        
        if (apply.getStartWeek() > apply.getEndWeek()) {
            throw new RuntimeException("开始周次不能大于结束周次");
        }
        
        if (apply.getTargetStartSection() > apply.getTargetEndSection()) {
            throw new RuntimeException("开始节次不能大于结束节次");
        }
        
        if (apply.getTargetClassroomId() == null) {
            apply.setTargetClassroomId(originalSchedule.getClassroomId());
        }
        
        Map<String, Object> conflictCheck = checkConflictForException(
            apply.getTargetWeekday(),
            apply.getTargetStartSection(),
            apply.getTargetEndSection(),
            apply.getTargetClassroomId(),
            apply.getTeacherId(),
            apply.getStartWeek(),
            apply.getEndWeek(),
            apply.getOriginalScheduleId()
        );
        
        if ((Boolean) conflictCheck.get("hasConflict")) {
            throw new RuntimeException("目标时间或教室存在冲突: " + conflictCheck.get("message"));
        }
        
        apply.setApplicantId(applicantId);
        apply.setStatus(STATUS_PENDING);
        apply.setApplyTime(LocalDateTime.now());
        
        courseSwapApplyMapper.insert(apply);
        
        logger.info("教师ID: {} 提交了调课申请，申请ID: {}，生效周次: {}-{}", 
            apply.getTeacherId(), apply.getId(), apply.getStartWeek(), apply.getEndWeek());
        
        return apply;
    }

    private Map<String, Object> checkConflictForException(Integer weekday, Integer startSection, Integer endSection,
                                                          Long classroomId, Long teacherId,
                                                          Integer startWeek, Integer endWeek,
                                                          Long excludeScheduleId) {
        Map<String, Object> result = new HashMap<>();
        result.put("hasConflict", false);
        result.put("message", "");
        
        StringBuilder conflicts = new StringBuilder();
        boolean hasConflict = false;
        
        List<ScheduleException> existingExceptions = findConflictingExceptions(
            teacherId, classroomId, weekday, startSection, endSection,
            startWeek, endWeek, excludeScheduleId
        );
        
        if (!existingExceptions.isEmpty()) {
            hasConflict = true;
            conflicts.append("目标时段存在调课冲突；");
        }
        
        List<Schedule> scheduleConflicts = findConflictingSchedules(
            teacherId, classroomId, weekday, startSection, endSection, excludeScheduleId
        );
        
        if (!scheduleConflicts.isEmpty()) {
            hasConflict = true;
            conflicts.append("目标时段存在原排课冲突；");
        }
        
        result.put("hasConflict", hasConflict);
        result.put("message", conflicts.toString());
        
        return result;
    }

    private List<ScheduleException> findConflictingExceptions(Long teacherId, Long classroomId,
                                                            Integer weekday, Integer startSection, Integer endSection,
                                                            Integer startWeek, Integer endWeek,
                                                            Long excludeScheduleId) {
        List<ScheduleException> allExceptions = new ArrayList<>();
        
        if (teacherId != null);
        QueryWrapper<ScheduleException> teacherQuery = new QueryWrapper<>();
        teacherQuery.eq("teacher_id", teacherId)
                    .eq("weekday", weekday)
                    .eq("status", 1);
        if (excludeScheduleId != null) {
            teacherQuery.ne("original_schedule_id", excludeScheduleId);
        }
        allExceptions.addAll(scheduleExceptionMapper.selectList(teacherQuery));
        
        if (classroomId != null) {
            QueryWrapper<ScheduleException> classroomQuery = new QueryWrapper<>();
            classroomQuery.eq("classroom_id", classroomId)
                         .eq("weekday", weekday)
                         .eq("status", 1);
            if (excludeScheduleId != null) {
                classroomQuery.ne("original_schedule_id", excludeScheduleId);
            }
            allExceptions.addAll(scheduleExceptionMapper.selectList(classroomQuery));
        }
        
        List<ScheduleException> conflicts = new ArrayList<>();
        for (ScheduleException exception : allExceptions) {
            if (isTimeOverlap(exception.getStartSection(), exception.getEndSection(), startSection, endSection)
                && isWeekOverlap(exception.getStartWeek(), exception.getEndWeek(), startWeek, endWeek)) {
                conflicts.add(exception);
            }
        }
        
        return conflicts;
    }

    private List<Schedule> findConflictingSchedules(Long teacherId, Long classroomId,
                                                      Integer weekday, Integer startSection, Integer endSection,
                                                      Long excludeScheduleId) {
        QueryWrapper<Schedule> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("weekday", weekday).eq("status", 1);
        
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        if (classroomId != null) {
            queryWrapper.eq("classroom_id", classroomId);
        }
        if (excludeScheduleId != null) {
            queryWrapper.ne("id", excludeScheduleId);
        }
        
        List<Schedule> allSchedules = scheduleMapper.selectList(queryWrapper);
        
        List<Schedule> conflicts = new ArrayList<>();
        for (Schedule schedule : allSchedules) {
            if (isTimeOverlap(schedule.getStartSection(), schedule.getEndSection(), startSection, endSection)) {
                conflicts.add(schedule);
            }
        }
        
        return conflicts;
    }

    private boolean isTimeOverlap(Integer s1Start, Integer s1End, Integer s2Start, Integer s2End) {
        return !(s1End < s2Start || s2End < s1Start);
    }

    private boolean isWeekOverlap(Integer w1Start, Integer w1End, Integer w2Start, Integer w2End) {
        return !(w1End < w2Start || w2End < w1Start);
    }

    @Transactional
    public CourseSwapApply approveApply(Long applyId, Long reviewerId, String reviewComment) {
        CourseSwapApply apply = courseSwapApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new RuntimeException("调课申请不存在");
        }
        
        if (apply.getStatus() != STATUS_PENDING) {
            throw new RuntimeException("该申请已被处理，无法重复审核");
        }
        
        Map<String, Object> conflictCheck = checkConflictForException(
            apply.getTargetWeekday(),
            apply.getTargetStartSection(),
            apply.getTargetEndSection(),
            apply.getTargetClassroomId(),
            apply.getTeacherId(),
            apply.getStartWeek(),
            apply.getEndWeek(),
            apply.getOriginalScheduleId()
        );
        
        if ((Boolean) conflictCheck.get("hasConflict")) {
            throw new RuntimeException("目标时间或教室存在冲突: " + conflictCheck.get("message"));
        }
        
        Schedule originalSchedule = scheduleMapper.selectById(apply.getOriginalScheduleId());
        if (originalSchedule == null) {
            throw new RuntimeException("原排课不存在");
        }
        
        Long classroomId = apply.getTargetClassroomId() != null 
            ? apply.getTargetClassroomId() 
            : originalSchedule.getClassroomId();
        
        ScheduleException exception = new ScheduleException();
        exception.setOriginalScheduleId(apply.getOriginalScheduleId());
        exception.setCourseSwapApplyId(applyId);
        exception.setCourseId(originalSchedule.getCourseId());
        exception.setTeacherId(apply.getTeacherId());
        exception.setClassroomId(classroomId);
        exception.setWeekday(apply.getTargetWeekday());
        exception.setStartSection(apply.getTargetStartSection());
        exception.setEndSection(apply.getTargetEndSection());
        exception.setStartWeek(apply.getStartWeek());
        exception.setEndWeek(apply.getEndWeek());
        exception.setExceptionType(EXCEPTION_TYPE_SWAP);
        exception.setStatus(1);
        exception.setCreateTime(LocalDateTime.now());
        
        scheduleExceptionMapper.insert(exception);
        
        apply.setStatus(STATUS_APPROVED);
        apply.setReviewerId(reviewerId);
        apply.setReviewComment(reviewComment);
        apply.setReviewTime(LocalDateTime.now());
        courseSwapApplyMapper.updateById(apply);
        
        sendCourseSwapNotification(apply, originalSchedule);
        
        logger.info("调课申请ID: {} 已通过审核，创建调课例外ID: {}", applyId, exception.getId());
        
        return apply;
    }

    private void sendCourseSwapNotification(CourseSwapApply apply, Schedule originalSchedule) {
        Course course = courseMapper.selectById(originalSchedule.getCourseId());
        
        Notification notification = new Notification();
        notification.setTeacherId(apply.getTeacherId());
        notification.setCourseId(originalSchedule.getCourseId());
        notification.setNotificationType("COURSE_SWAP");
        notification.setTitle("调课申请已批准");
        
        String content = String.format(
            "您的调课申请已批准：%s（周%s 第%s-%s节，教室%s）调整为：周%s 第%s-%s节，教室%s。生效周次：第%s-%s周。",
            course != null ? course.getCourseName() : "课程",
            getWeekdayName(originalSchedule.getWeekday()),
            originalSchedule.getStartSection(),
            originalSchedule.getEndSection(),
            originalSchedule.getEndSection(),
            getWeekdayName(apply.getTargetWeekday()),
            apply.getTargetStartSection(),
            apply.getTargetEndSection(),
            apply.getTargetClassroomId() != null ? apply.getTargetClassroomId() : originalSchedule.getClassroomId(),
            apply.getStartWeek(),
            apply.getEndWeek()
        );
        
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setStatus(1);
        notification.setCreateTime(LocalDateTime.now());
        
        notificationMapper.insert(notification);
        
        logger.info("已为教师ID: {} 发送调课通知", apply.getTeacherId());
    }

    private String getWeekdayName(Integer weekday) {
        String[] weekdays = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        return weekday != null && weekday >= 1 && weekday <= 7 ? weekdays[weekday] : "";
    }

    @Transactional
    public CourseSwapApply rejectApply(Long applyId, Long reviewerId, String reviewComment) {
        CourseSwapApply apply = courseSwapApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new RuntimeException("调课申请不存在");
        }
        
        if (apply.getStatus() != STATUS_PENDING) {
            throw new RuntimeException("该申请已被处理，无法重复审核");
        }
        
        apply.setStatus(STATUS_REJECTED);
        apply.setReviewerId(reviewerId);
        apply.setReviewComment(reviewComment);
        apply.setReviewTime(LocalDateTime.now());
        courseSwapApplyMapper.updateById(apply);
        
        logger.info("调课申请ID: {} 已被拒绝", applyId);
        
        return apply;
    }

    @Transactional
    public CourseSwapApply cancelApply(Long applyId, Long teacherId) {
        CourseSwapApply apply = courseSwapApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new RuntimeException("调课申请不存在");
        }
        
        if (!apply.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("您不是该申请的提交者，无法撤销");
        }
        
        if (apply.getStatus() != STATUS_PENDING) {
            throw new RuntimeException("该申请已被处理，无法撤销");
        }
        
        apply.setStatus(STATUS_CANCELLED);
        courseSwapApplyMapper.updateById(apply);
        
        logger.info("调课申请ID: {} 已被撤销", applyId);
        
        return apply;
    }

    @Transactional
    public boolean cancelScheduleException(Long exceptionId) {
        ScheduleException exception = scheduleExceptionMapper.selectById(exceptionId);
        if (exception == null) {
            return false;
        }
        
        exception.setStatus(0);
        boolean result = scheduleExceptionMapper.updateById(exception) > 0;
        
        if (result && exception.getCourseSwapApplyId() != null) {
            CourseSwapApply apply = courseSwapApplyMapper.selectById(exception.getCourseSwapApplyId());
            if (apply != null) {
                apply.setStatus(STATUS_CANCELLED);
                courseSwapApplyMapper.updateById(apply);
            }
        }
        
        logger.info("调课例外ID: {} 已被撤销", exceptionId);
        return result;
    }

    public List<Classroom> getAvailableClassrooms(Integer weekday, Integer startSection, Integer endSection, 
                                                   Long excludeScheduleId) {
        List<Classroom> allClassrooms = classroomMapper.selectList(
            new QueryWrapper<Classroom>().eq("status", 1)
        );
        
        if (weekday == null || startSection == null || endSection == null) {
            return allClassrooms;
        }
        
        List<Classroom> availableClassrooms = new ArrayList<>();
        
        for (Classroom classroom : allClassrooms) {
            List<ScheduleException> exceptionConflicts = findConflictingExceptions(
                null, classroom.getId(), weekday, startSection, endSection,
                1, 20, excludeScheduleId
            );
            
            List<Schedule> scheduleConflicts = findConflictingSchedules(
                null, classroom.getId(), weekday, startSection, endSection, excludeScheduleId
            );
            
            if (exceptionConflicts.isEmpty() && scheduleConflicts.isEmpty()) {
                availableClassrooms.add(classroom);
            }
        }
        
        return availableClassrooms;
    }

    public Map<String, Object> getApplyStatistics(Long teacherId) {
        Map<String, Object> stats = new HashMap<>();
        
        QueryWrapper<CourseSwapApply> queryWrapper = new QueryWrapper<>();
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        
        queryWrapper.eq("status", STATUS_PENDING);
        Long pending = courseSwapApplyMapper.selectCount(queryWrapper);
        
        queryWrapper.clear();
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        queryWrapper.eq("status", STATUS_APPROVED);
        Long approved = courseSwapApplyMapper.selectCount(queryWrapper);
        
        queryWrapper.clear();
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        queryWrapper.eq("status", STATUS_REJECTED);
        Long rejected = courseSwapApplyMapper.selectCount(queryWrapper);
        
        stats.put("pending", pending);
        stats.put("approved", approved);
        stats.put("rejected", rejected);
        stats.put("total", pending + approved + rejected);
        
        return stats;
    }
}
