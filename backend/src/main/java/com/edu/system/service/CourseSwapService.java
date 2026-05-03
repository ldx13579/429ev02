package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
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
    private AttendanceMapper attendanceMapper;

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
        List<CourseSwapApply> applies = courseSwapApplyMapper.selectByStatusWithDetail(null);
        for (CourseSwapApply apply : applies) {
            if (apply.getId().equals(applyId)) {
                return apply;
            }
        }
        return null;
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
        
        Map<String, Object> conflictCheck = checkConflict(
            apply.getTargetWeekday(),
            apply.getTargetStartSection(),
            apply.getTargetEndSection(),
            apply.getTargetClassroomId(),
            apply.getTeacherId(),
            apply.getOriginalScheduleId()
        );
        
        if ((Boolean) conflictCheck.get("hasConflict")) {
            throw new RuntimeException("目标时间或教室存在冲突: " + conflictCheck.get("message"));
        }
        
        apply.setApplicantId(applicantId);
        apply.setStatus(STATUS_PENDING);
        apply.setApplyTime(LocalDateTime.now());
        
        courseSwapApplyMapper.insert(apply);
        
        logger.info("教师ID: {} 提交了调课申请，申请ID: {}", apply.getTeacherId(), apply.getId());
        return apply;
    }

    public Map<String, Object> checkConflict(Integer weekday, Integer startSection, Integer endSection,
                                              Long classroomId, Long teacherId, Long excludeScheduleId) {
        Map<String, Object> result = new HashMap<>();
        result.put("hasConflict", false);
        result.put("message", "");
        
        StringBuilder conflicts = new StringBuilder();
        boolean hasConflict = false;
        
        if (classroomId != null) {
            List<Schedule> classroomConflicts = findConflictingSchedules(null, classroomId, weekday, startSection, endSection, excludeScheduleId);
            if (!classroomConflicts.isEmpty()) {
                hasConflict = true;
                conflicts.append("教室冲突；");
            }
        }
        
        if (teacherId != null) {
            List<Schedule> teacherConflicts = findConflictingSchedules(teacherId, null, weekday, startSection, endSection, excludeScheduleId);
            if (!teacherConflicts.isEmpty()) {
                hasConflict = true;
                conflicts.append("教师时间冲突；");
            }
        }
        
        result.put("hasConflict", hasConflict);
        result.put("message", conflicts.toString());
        
        return result;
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
            if (isTimeOverlap(
                schedule.getStartSection(), schedule.getEndSection(),
                startSection, endSection
            )) {
                conflicts.add(schedule);
            }
        }
        
        return conflicts;
    }

    private boolean isTimeOverlap(Integer s1Start, Integer s1End, Integer s2Start, Integer s2End) {
        return !(s1End < s2Start || s2End < s1Start);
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
        
        Map<String, Object> conflictCheck = checkConflict(
            apply.getTargetWeekday(),
            apply.getTargetStartSection(),
            apply.getTargetEndSection(),
            apply.getTargetClassroomId(),
            apply.getTeacherId(),
            apply.getOriginalScheduleId()
        );
        
        if ((Boolean) conflictCheck.get("hasConflict")) {
            throw new RuntimeException("目标时间或教室存在冲突: " + conflictCheck.get("message"));
        }
        
        Schedule originalSchedule = scheduleMapper.selectById(apply.getOriginalScheduleId());
        if (originalSchedule == null) {
            throw new RuntimeException("原排课不存在");
        }
        
        UpdateWrapper<Schedule> scheduleUpdate = new UpdateWrapper<>();
        scheduleUpdate.eq("id", apply.getOriginalScheduleId())
                     .set("weekday", apply.getTargetWeekday())
                     .set("start_section", apply.getTargetStartSection())
                     .set("end_section", apply.getTargetEndSection());
        
        if (apply.getTargetClassroomId() != null) {
            scheduleUpdate.set("classroom_id", apply.getTargetClassroomId());
        }
        
        scheduleMapper.update(null, scheduleUpdate);
        
        apply.setStatus(STATUS_APPROVED);
        apply.setReviewerId(reviewerId);
        apply.setReviewComment(reviewComment);
        apply.setReviewTime(LocalDateTime.now());
        courseSwapApplyMapper.updateById(apply);
        
        logger.info("调课申请ID: {} 已通过审核，原排课已更新", applyId);
        
        return apply;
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

    public List<Classroom> getAvailableClassrooms(Integer weekday, Integer startSection, Integer endSection, Long excludeScheduleId) {
        List<Classroom> allClassrooms = classroomMapper.selectList(
            new QueryWrapper<Classroom>().eq("status", 1)
        );
        
        if (weekday == null || startSection == null || endSection == null) {
            return allClassrooms;
        }
        
        List<Classroom> availableClassrooms = new ArrayList<>();
        
        for (Classroom classroom : allClassrooms) {
            List<Schedule> conflicts = findConflictingSchedules(
                null, classroom.getId(), weekday, startSection, endSection, excludeScheduleId
            );
            if (conflicts.isEmpty()) {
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
