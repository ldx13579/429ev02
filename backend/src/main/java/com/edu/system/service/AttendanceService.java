package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.dto.AttendanceDTO;
import com.edu.system.entity.Attendance;
import com.edu.system.entity.Course;
import com.edu.system.entity.Schedule;
import com.edu.system.entity.StudentCourse;
import com.edu.system.mapper.AttendanceMapper;
import com.edu.system.mapper.CourseMapper;
import com.edu.system.mapper.ScheduleMapper;
import com.edu.system.mapper.StudentCourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    public boolean isTeacherOfCourse(Long teacherId, Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return false;
        }
        return teacherId.equals(course.getTeacherId());
    }

    public boolean isTeacherOfSchedule(Long teacherId, Long scheduleId) {
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            return false;
        }
        return teacherId.equals(schedule.getTeacherId());
    }

    @Transactional
    public boolean saveAttendance(AttendanceDTO attendanceDTO, Long currentTeacherId) {
        if (currentTeacherId != null) {
            if (attendanceDTO.getScheduleId() != null && !isTeacherOfSchedule(currentTeacherId, attendanceDTO.getScheduleId())) {
                throw new RuntimeException("您不是该课程的任课教师，无法记录考勤");
            }
            if (attendanceDTO.getCourseId() != null && !isTeacherOfCourse(currentTeacherId, attendanceDTO.getCourseId())) {
                throw new RuntimeException("您不是该课程的任课教师，无法记录考勤");
            }
        }

        QueryWrapper<Attendance> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("schedule_id", attendanceDTO.getScheduleId())
                .eq("student_id", attendanceDTO.getStudentId())
                .eq("attendance_date", attendanceDTO.getAttendanceDate())
                .eq("section", attendanceDTO.getSection());
        
        Attendance exist = attendanceMapper.selectOne(queryWrapper);
        
        if (exist == null) {
            Attendance attendance = new Attendance();
            attendance.setScheduleId(attendanceDTO.getScheduleId());
            attendance.setStudentId(attendanceDTO.getStudentId());
            attendance.setCourseId(attendanceDTO.getCourseId());
            attendance.setTeacherId(attendanceDTO.getTeacherId());
            attendance.setAttendanceDate(attendanceDTO.getAttendanceDate());
            attendance.setWeekday(attendanceDTO.getWeekday());
            attendance.setSection(attendanceDTO.getSection());
            attendance.setStatus(attendanceDTO.getStatus());
            attendance.setRemark(attendanceDTO.getRemark());
            return attendanceMapper.insert(attendance) > 0;
        } else {
            exist.setStatus(attendanceDTO.getStatus());
            exist.setRemark(attendanceDTO.getRemark());
            return attendanceMapper.updateById(exist) > 0;
        }
    }

    @Transactional
    public boolean batchSaveAttendance(List<AttendanceDTO> attendanceList, Long currentTeacherId) {
        for (AttendanceDTO dto : attendanceList) {
            saveAttendance(dto, currentTeacherId);
        }
        return true;
    }

    public List<Attendance> getAttendanceByScheduleAndDate(Long scheduleId, LocalDate attendanceDate) {
        return attendanceMapper.selectByScheduleAndDate(scheduleId, attendanceDate);
    }

    public List<StudentCourse> getStudentsForAttendance(Long courseId) {
        return studentCourseMapper.selectByCourseIdWithStudent(courseId);
    }

    public Page<Attendance> getAttendancePage(int page, int size, Long courseId, Long studentId, 
                                                LocalDate startDate, LocalDate endDate, String status) {
        Page<Attendance> pageParam = new Page<>(page, size);
        QueryWrapper<Attendance> queryWrapper = new QueryWrapper<>();
        
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        if (studentId != null) {
            queryWrapper.eq("student_id", studentId);
        }
        if (startDate != null) {
            queryWrapper.ge("attendance_date", startDate);
        }
        if (endDate != null) {
            queryWrapper.le("attendance_date", endDate);
        }
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("attendance_date");
        
        return attendanceMapper.selectPage(pageParam, queryWrapper);
    }

    public Map<String, Object> getAttendanceStatistics(Long courseId, Long studentId) {
        List<Attendance> attendanceList;
        if (courseId != null) {
            attendanceList = attendanceMapper.selectByCourseIdWithDetail(courseId);
        } else if (studentId != null) {
            QueryWrapper<Attendance> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("student_id", studentId);
            attendanceList = attendanceMapper.selectList(queryWrapper);
        } else {
            attendanceList = new ArrayList<>();
        }

        int total = attendanceList.size();
        int present = 0;
        int absent = 0;
        int late = 0;
        int leave = 0;

        for (Attendance attendance : attendanceList) {
            switch (attendance.getStatus()) {
                case "PRESENT":
                    present++;
                    break;
                case "ABSENT":
                    absent++;
                    break;
                case "LATE":
                    late++;
                    break;
                case "LEAVE":
                    leave++;
                    break;
            }
        }

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("total", total);
        statistics.put("present", present);
        statistics.put("absent", absent);
        statistics.put("late", late);
        statistics.put("leave", leave);
        statistics.put("attendanceRate", total > 0 ? String.format("%.2f", (double) (present + leave) / total * 100) : "0.00");

        return statistics;
    }
}
