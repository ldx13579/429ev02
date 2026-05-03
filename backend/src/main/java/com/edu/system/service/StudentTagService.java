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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudentTagService {

    private static final Logger logger = LoggerFactory.getLogger(StudentTagService.class);

    public static final String TAG_CONTINUOUS_ABSENT = "CONTINUOUS_ABSENT";
    public static final String TAG_LATE_HOMEWORK = "LATE_HOMEWORK";
    public static final String TAG_LOW_SCORE = "LOW_SCORE";
    public static final String TAG_MULTIPLE_ISSUES = "MULTIPLE_ISSUES";

    public static final int CONTINUOUS_ABSENT_THRESHOLD = 3;
    public static final double LATE_RATE_THRESHOLD = 0.8;
    public static final int LOW_SCORE_THRESHOLD = 60;

    @Autowired
    private StudentTagMapper studentTagMapper;

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private HomeworkSubmitMapper homeworkSubmitMapper;

    @Autowired
    private HomeworkMapper homeworkMapper;

    @Autowired
    private MidtermGradeMapper midtermGradeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    public List<StudentTag> getTagsByStudent(Long studentId) {
        return studentTagMapper.selectByStudentIdWithDetail(studentId);
    }

    public List<StudentTag> getTagsByCourse(Long courseId) {
        return studentTagMapper.selectByCourseIdWithDetail(courseId);
    }

    public List<StudentTag> getTagsByTagCode(String tagCode) {
        return studentTagMapper.selectByTagCodeWithDetail(tagCode);
    }

    public List<StudentTag> getUnnotifiedTags() {
        return studentTagMapper.selectUnnotifiedTags();
    }

    public Page<StudentTag> getTagPage(int page, int size, Long studentId, Long courseId, String tagCode, Integer isActive) {
        Page<StudentTag> pageParam = new Page<>(page, size);
        QueryWrapper<StudentTag> queryWrapper = new QueryWrapper<>();
        
        if (studentId != null) {
            queryWrapper.eq("student_id", studentId);
        }
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        if (tagCode != null && !tagCode.isEmpty()) {
            queryWrapper.eq("tag_code", tagCode);
        }
        if (isActive != null) {
            queryWrapper.eq("is_active", isActive);
        }
        queryWrapper.orderByDesc("create_time");
        
        return studentTagMapper.selectPage(pageParam, queryWrapper);
    }

    @Transactional
    public void checkAndCreateTags() {
        logger.info("开始检查学困生标签...");
        
        QueryWrapper<User> studentQuery = new QueryWrapper<>();
        studentQuery.eq("role", "STUDENT").eq("status", 1);
        List<User> students = userMapper.selectList(studentQuery);
        
        int tagCreatedCount = 0;
        int studentsChecked = 0;
        
        for (User student : students) {
            try {
                List<StudentTag> newTags = checkStudentTags(student.getId());
                tagCreatedCount += newTags.size();
                studentsChecked++;
            } catch (Exception e) {
                logger.error("检查学生ID: {} 标签时出错: {}", student.getId(), e.getMessage(), e);
            }
        }
        
        logger.info("学困生标签检查完成，检查了 {} 个学生，创建了 {} 个标签", studentsChecked, tagCreatedCount);
    }

    @Transactional
    public List<StudentTag> checkStudentTags(Long studentId) {
        List<StudentTag> newTags = new ArrayList<>();
        
        QueryWrapper<Course> courseQuery = new QueryWrapper<>();
        courseQuery.eq("status", 1);
        List<Course> courses = courseMapper.selectList(courseQuery);
        
        boolean hasAnyIssue = false;
        
        for (Course course : courses) {
            boolean hasIssue = false;
            
            StudentTag continuousAbsentTag = checkContinuousAbsent(studentId, course.getId());
            if (continuousAbsentTag != null) {
                newTags.add(continuousAbsentTag);
                hasIssue = true;
            }
            
            StudentTag lateHomeworkTag = checkLateHomework(studentId, course.getId());
            if (lateHomeworkTag != null) {
                newTags.add(lateHomeworkTag);
                hasIssue = true;
            }
            
            StudentTag lowScoreTag = checkLowScore(studentId, course.getId());
            if (lowScoreTag != null) {
                newTags.add(lowScoreTag);
                hasIssue = true;
            }
            
            if (hasIssue) {
                hasAnyIssue = true;
            }
        }
        
        if (hasAnyIssue && newTags.size() >= 2) {
            StudentTag multipleTag = createMultipleIssuesTag(studentId, newTags.size());
            if (multipleTag != null) {
                newTags.add(multipleTag);
            }
        }
        
        return newTags;
    }

    private StudentTag checkContinuousAbsent(Long studentId, Long courseId) {
        QueryWrapper<com.edu.system.entity.Attendance> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId)
                   .eq("course_id", courseId)
                   .orderByDesc("attendance_date")
                   .last("LIMIT " + CONTINUOUS_ABSENT_THRESHOLD);
        
        List<com.edu.system.entity.Attendance> recentAttendances = attendanceMapper.selectList(queryWrapper);
        
        if (recentAttendances.size() < CONTINUOUS_ABSENT_THRESHOLD) {
            return null;
        }
        
        long absentCount = recentAttendances.stream()
                .filter(a -> "ABSENT".equals(a.getStatus()))
                .count();
        
        if (absentCount >= CONTINUOUS_ABSENT_THRESHOLD) {
            if (tagExists(studentId, courseId, TAG_CONTINUOUS_ABSENT)) {
                return null;
            }
            
            StudentTag tag = new StudentTag();
            tag.setStudentId(studentId);
            tag.setCourseId(courseId);
            tag.setTagCode(TAG_CONTINUOUS_ABSENT);
            tag.setTagName("连续缺课");
            tag.setTagLevel("IMPORTANT");
            tag.setDescription("学生连续" + CONTINUOUS_ABSENT_THRESHOLD + "次缺勤");
            tag.setRelatedValue(String.valueOf(CONTINUOUS_ABSENT_THRESHOLD));
            tag.setIsActive(1);
            tag.setIsNotified(0);
            tag.setStartTime(LocalDateTime.now());
            tag.setCreateTime(LocalDateTime.now());
            
            studentTagMapper.insert(tag);
            logger.info("为学生ID: {} 课程ID: {} 创建连续缺课标签", studentId, courseId);
            
            sendTagNotification(tag, courseId);
            return tag;
        }
        
        return null;
    }

    private StudentTag checkLateHomework(Long studentId, Long courseId) {
        QueryWrapper<Homework> homeworkQuery = new QueryWrapper<>();
        homeworkQuery.eq("course_id", courseId).eq("status", 1);
        List<Homework> homeworks = homeworkMapper.selectList(homeworkQuery);
        
        if (homeworks.isEmpty()) {
            return null;
        }
        
        QueryWrapper<HomeworkSubmit> submitQuery = new QueryWrapper<>();
        submitQuery.eq("student_id", studentId).eq("status", 1);
        List<Long> homeworkIds = homeworks.stream().map(Homework::getId).collect(Collectors.toList());
        if (!homeworkIds.isEmpty()) {
            submitQuery.in("homework_id", homeworkIds);
        }
        List<HomeworkSubmit> submits = homeworkSubmitMapper.selectList(submitQuery);
        
        if (submits.isEmpty()) {
            return null;
        }
        
        long lateCount = submits.stream()
                .filter(s -> s.getIsLate() != null && s.getIsLate() == 1)
                .count();
        
        double lateRate = (double) lateCount / submits.size();
        
        if (lateRate >= LATE_RATE_THRESHOLD) {
            if (tagExists(studentId, courseId, TAG_LATE_HOMEWORK)) {
                return null;
            }
            
            StudentTag tag = new StudentTag();
            tag.setStudentId(studentId);
            tag.setCourseId(courseId);
            tag.setTagCode(TAG_LATE_HOMEWORK);
            tag.setTagName("作业迟交");
            tag.setTagLevel(lateRate >= 0.9 ? "URGENT" : "IMPORTANT");
            tag.setDescription("学生作业迟交率达" + String.format("%.0f", lateRate * 100) + "%");
            tag.setRelatedValue(String.format("%.0f%%", lateRate * 100));
            tag.setIsActive(1);
            tag.setIsNotified(0);
            tag.setStartTime(LocalDateTime.now());
            tag.setCreateTime(LocalDateTime.now());
            
            studentTagMapper.insert(tag);
            logger.info("为学生ID: {} 课程ID: {} 创建作业迟交标签", studentId, courseId);
            
            sendTagNotification(tag, courseId);
            return tag;
        }
        
        return null;
    }

    private StudentTag checkLowScore(Long studentId, Long courseId) {
        QueryWrapper<MidtermGrade> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId)
                   .eq("course_id", courseId)
                   .orderByDesc("create_time")
                   .last("LIMIT 1");
        
        MidtermGrade grade = midtermGradeMapper.selectOne(queryWrapper);
        
        if (grade == null || grade.getScore() == null) {
            return null;
        }
        
        if (grade.getScore().compareTo(new java.math.BigDecimal(LOW_SCORE_THRESHOLD)) < 0) {
            if (tagExists(studentId, courseId, TAG_LOW_SCORE)) {
                return null;
            }
            
            StudentTag tag = new StudentTag();
            tag.setStudentId(studentId);
            tag.setCourseId(courseId);
            tag.setTagCode(TAG_LOW_SCORE);
            tag.setTagName("成绩预警");
            tag.setTagLevel(grade.getScore().compareTo(new java.math.BigDecimal("50")) < 0 ? "URGENT" : "IMPORTANT");
            tag.setDescription("学生期中成绩: " + grade.getScore() + " 分，低于及格线");
            tag.setRelatedValue(grade.getScore().toString());
            tag.setIsActive(1);
            tag.setIsNotified(0);
            tag.setStartTime(LocalDateTime.now());
            tag.setCreateTime(LocalDateTime.now());
            
            studentTagMapper.insert(tag);
            logger.info("为学生ID: {} 课程ID: {} 创建成绩预警标签", studentId, courseId);
            
            sendTagNotification(tag, courseId);
            return tag;
        }
        
        return null;
    }

    private StudentTag createMultipleIssuesTag(Long studentId, int issueCount) {
        if (tagExists(studentId, null, TAG_MULTIPLE_ISSUES)) {
            return null;
        }
        
        StudentTag tag = new StudentTag();
        tag.setStudentId(studentId);
        tag.setCourseId(null);
        tag.setTagCode(TAG_MULTIPLE_ISSUES);
        tag.setTagName("多问题学生");
        tag.setTagLevel("URGENT");
        tag.setDescription("学生存在 " + issueCount + " 个学习问题，需要重点关注");
        tag.setRelatedValue(String.valueOf(issueCount));
        tag.setIsActive(1);
        tag.setIsNotified(0);
        tag.setStartTime(LocalDateTime.now());
        tag.setCreateTime(LocalDateTime.now());
        
        studentTagMapper.insert(tag);
        logger.info("为学生ID: {} 创建多问题学生标签", studentId);
        
        sendMultipleIssuesTagNotification(tag, studentId);
        return tag;
    }

    private void sendTagNotification(StudentTag tag, Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null || course.getTeacherId() == null) {
            return;
        }
        
        User student = userMapper.selectById(tag.getStudentId());
        String studentName = student != null ? student.getName() : "学生";
        
        String levelText = getLevelText(tag.getTagLevel());
        
        Notification notification = new Notification();
        notification.setTeacherId(course.getTeacherId());
        notification.setStudentId(tag.getStudentId());
        notification.setCourseId(courseId);
        notification.setStudentTagId(tag.getId());
        notification.setNotificationType("TAG");
        notification.setTitle(levelText + "：" + studentName + " " + tag.getTagName());
        notification.setContent("学生：" + studentName + 
            "，标签：" + tag.getTagName() + 
            "，级别：" + levelText + 
            "，详情：" + (tag.getDescription() != null ? tag.getDescription() : "") +
            "，相关数值：" + (tag.getRelatedValue() != null ? tag.getRelatedValue() : "");
        notification.setTagCode(tag.getTagCode());
        notification.setTagName(tag.getTagName());
        notification.setIsRead(0);
        notification.setStatus(1);
        notification.setCreateTime(LocalDateTime.now());
        
        notificationMapper.insert(notification);
        
        tag.setIsNotified(1);
        studentTagMapper.updateById(tag);
        
        logger.info("已为教师ID: {} 发送标签通知，标签ID: {}", course.getTeacherId(), tag.getId());
    }

    private void sendMultipleIssuesTagNotification(StudentTag tag, Long studentId) {
        QueryWrapper<StudentCourse> studentCourseQuery = new QueryWrapper<>();
        studentCourseQuery.eq("student_id", studentId);
        List<StudentCourse> studentCourses = studentCourseMapper.selectList(studentCourseQuery);
        
        Set<Long> teacherIds = new HashSet<>();
        
        if (studentCourses != null && !studentCourses.isEmpty()) {
            for (StudentCourse sc : studentCourses) {
                Course course = courseMapper.selectById(sc.getCourseId());
                if (course != null && course.getTeacherId() != null) {
                    teacherIds.add(course.getTeacherId());
                }
            }
        }
        
        if (teacherIds.isEmpty()) {
            logger.warn("学生ID: {} 没有找到关联的教师，跳过多问题学生标签通知", studentId);
            tag.setIsNotified(1);
            studentTagMapper.updateById(tag);
            return;
        }
        
        User student = userMapper.selectById(studentId);
        String studentName = student != null ? student.getName() : "学生";
        
        for (Long teacherId : teacherIds) {
            Notification notification = new Notification();
            notification.setTeacherId(teacherId);
            notification.setStudentId(studentId);
            notification.setCourseId(null);
            notification.setStudentTagId(tag.getId());
            notification.setNotificationType("TAG");
            notification.setTitle("紧急：" + studentName + " 多问题学生标签");
            notification.setContent("学生：" + studentName + 
                "被标记为多问题学生，存在 " + tag.getRelatedValue() + " 个学习问题，需要重点关注。");
            notification.setTagCode(tag.getTagCode());
            notification.setTagName(tag.getTagName());
            notification.setIsRead(0);
            notification.setStatus(1);
            notification.setCreateTime(LocalDateTime.now());
            
            notificationMapper.insert(notification);
            logger.info("已为教师ID: {} 发送多问题学生标签通知，学生ID: {}", teacherId, studentId);
        }
        
        tag.setIsNotified(1);
        studentTagMapper.updateById(tag);
    }

    private String getLevelText(String tagLevel) {
        if ("URGENT".equals(tagLevel)) {
            return "紧急预警";
        } else if ("IMPORTANT".equals(tagLevel)) {
            return "重要预警";
        }
        return "一般预警";
    }

    private boolean tagExists(Long studentId, Long courseId, String tagCode) {
        QueryWrapper<StudentTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId)
                   .eq("tag_code", tagCode)
                   .eq("is_active", 1);
        
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        
        return studentTagMapper.selectCount(queryWrapper) > 0;
    }

    @Transactional
    public boolean markAsNotified(Long tagId) {
        StudentTag tag = new StudentTag();
        tag.setId(tagId);
        tag.setIsNotified(1);
        return studentTagMapper.updateById(tag) > 0;
    }

    @Transactional
    public boolean dismissTag(Long tagId) {
        StudentTag tag = studentTagMapper.selectById(tagId);
        if (tag == null) {
            return false;
        }
        
        tag.setIsActive(0);
        tag.setEndTime(LocalDateTime.now());
        return studentTagMapper.updateById(tag) > 0;
    }

    public Map<String, Object> getTeacherNotifications(Long teacherId) {
        Map<String, Object> result = new HashMap<>();
        
        QueryWrapper<Course> courseQuery = new QueryWrapper<>();
        courseQuery.eq("teacher_id", teacherId).eq("status", 1);
        List<Course> courses = courseMapper.selectList(courseQuery);
        
        List<Long> courseIds = courses.stream().map(Course::getId).collect(Collectors.toList());
        
        List<StudentTag> allTags = new ArrayList<>();
        if (!courseIds.isEmpty()) {
            for (Long courseId : courseIds) {
                List<StudentTag> courseTags = studentTagMapper.selectByCourseIdWithDetail(courseId);
                allTags.addAll(courseTags);
            }
        }
        
        List<StudentTag> unnotifiedTags = allTags.stream()
                .filter(t -> t.getIsNotified() != null && t.getIsNotified() == 0)
                .collect(Collectors.toList());
        
        Map<String, Long> tagCount = new HashMap<>();
        for (StudentTag tag : allTags) {
            if (tag.getIsActive() != null && tag.getIsActive() == 1) {
                String tagName = tag.getTagName() != null ? tag.getTagName() : tag.getTagCode();
                tagCount.put(tagName, tagCount.getOrDefault(tagName, 0L) + 1);
            }
        }
        
        result.put("allTags", allTags);
        result.put("unnotifiedTags", unnotifiedTags);
        result.put("tagCount", tagCount);
        result.put("totalActiveTags", allTags.stream()
                .filter(t -> t.getIsActive() != null && t.getIsActive() == 1)
                .count());
        
        return result;
    }
}
