package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.Classroom;
import com.edu.system.entity.Schedule;
import com.edu.system.entity.User;
import com.edu.system.mapper.ClassroomMapper;
import com.edu.system.mapper.ScheduleMapper;
import com.edu.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ClassroomMapper classroomMapper;

    public List<Schedule> checkConflict(Schedule schedule) {
        QueryWrapper<Schedule> queryWrapper = new QueryWrapper<>();
        
        boolean teacherConflict = false;
        boolean classroomConflict = false;
        
        if (schedule.getTeacherId() != null) {
            queryWrapper.eq("teacher_id", schedule.getTeacherId())
                    .eq("weekday", schedule.getWeekday())
                    .eq("status", 1)
                    .and(w -> w
                            .between("start_section", schedule.getStartSection(), schedule.getEndSection())
                            .or()
                            .between("end_section", schedule.getStartSection(), schedule.getEndSection())
                            .or()
                            .and(w2 -> w2.le("start_section", schedule.getStartSection()).ge("end_section", schedule.getEndSection()))
                    );
            
            if (schedule.getId() != null) {
                queryWrapper.ne("id", schedule.getId());
            }
            
            List<Schedule> teacherConflicts = scheduleMapper.selectList(queryWrapper);
            if (!teacherConflicts.isEmpty()) {
                teacherConflict = true;
            }
        }
        
        if (schedule.getClassroomId() != null) {
            QueryWrapper<Schedule> classroomWrapper = new QueryWrapper<>();
            classroomWrapper.eq("classroom_id", schedule.getClassroomId())
                    .eq("weekday", schedule.getWeekday())
                    .eq("status", 1)
                    .and(w -> w
                            .between("start_section", schedule.getStartSection(), schedule.getEndSection())
                            .or()
                            .between("end_section", schedule.getStartSection(), schedule.getEndSection())
                            .or()
                            .and(w2 -> w2.le("start_section", schedule.getStartSection()).ge("end_section", schedule.getEndSection()))
                    );
            
            if (schedule.getId() != null) {
                classroomWrapper.ne("id", schedule.getId());
            }
            
            List<Schedule> classroomConflicts = scheduleMapper.selectList(classroomWrapper);
            if (!classroomConflicts.isEmpty()) {
                classroomConflict = true;
            }
            
            return classroomConflicts;
        }
        
        return scheduleMapper.selectList(queryWrapper);
    }

    @Transactional
    public boolean addSchedule(Schedule schedule) {
        List<Schedule> conflicts = checkConflict(schedule);
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("排课冲突：教师或教室在该时间段已有安排");
        }
        
        schedule.setStatus(1);
        return scheduleMapper.insert(schedule) > 0;
    }

    @Transactional
    public boolean updateSchedule(Schedule schedule) {
        List<Schedule> conflicts = checkConflict(schedule);
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("排课冲突：教师或教室在该时间段已有安排");
        }
        
        return scheduleMapper.updateById(schedule) > 0;
    }

    public boolean deleteSchedule(Long id) {
        Schedule schedule = new Schedule();
        schedule.setId(id);
        schedule.setStatus(0);
        return scheduleMapper.updateById(schedule) > 0;
    }

    public List<Schedule> getAllSchedules() {
        return scheduleMapper.selectScheduleListWithDetail();
    }

    public Page<Schedule> getSchedulePage(int page, int size, Long teacherId, Long courseId, Integer weekday) {
        Page<Schedule> pageParam = new Page<>(page, size);
        QueryWrapper<Schedule> queryWrapper = new QueryWrapper<>();
        
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        if (weekday != null) {
            queryWrapper.eq("weekday", weekday);
        }
        queryWrapper.eq("status", 1).orderByAsc("weekday", "start_section");
        
        return scheduleMapper.selectPage(pageParam, queryWrapper);
    }

    public List<Schedule> getTeacherSchedules(Long teacherId) {
        return scheduleMapper.selectByTeacherIdWithDetail(teacherId);
    }

    public Schedule getScheduleById(Long id) {
        return scheduleMapper.selectByIdWithDetail(id);
    }

    public List<User> getAllTeachers() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role", "TEACHER").eq("status", 1);
        return userMapper.selectList(queryWrapper);
    }

    public List<Classroom> getAllClassrooms() {
        QueryWrapper<Classroom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        return classroomMapper.selectList(queryWrapper);
    }
}
