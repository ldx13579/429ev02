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
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MakeupExamService {

    private static final Logger logger = LoggerFactory.getLogger(MakeupExamService.class);

    @Autowired
    private MakeupExamMapper makeupExamMapper;

    @Autowired
    private MakeupExamStudentMapper makeupExamStudentMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ClassroomMapper classroomMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    public List<Map<String, Object>> getFailedCoursesList() {
        QueryWrapper<Grade> gradeWrapper = new QueryWrapper<>();
        gradeWrapper.eq("is_passed", 0).eq("status", 2);
        List<Grade> failedGrades = gradeMapper.selectList(gradeWrapper);
        
        Map<Long, List<Grade>> courseGrades = failedGrades.stream()
                .collect(Collectors.groupingBy(Grade::getCourseId));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, List<Grade>> entry : courseGrades.entrySet()) {
            Long courseId = entry.getKey();
            Course course = courseMapper.selectById(courseId);
            if (course != null) {
                Map<String, Object> courseInfo = new HashMap<>();
                courseInfo.put("courseId", courseId);
                courseInfo.put("courseCode", course.getCourseCode());
                courseInfo.put("courseName", course.getCourseName());
                courseInfo.put("credits", course.getCredits());
                courseInfo.put("teacherId", course.getTeacherId());
                courseInfo.put("failedCount", entry.getValue().size());
                courseInfo.put("failedStudents", entry.getValue().stream()
                        .map(g -> {
                            Map<String, Object> student = new HashMap<>();
                            student.put("studentId", g.getStudentId());
                            student.put("originalScore", g.getTotalScore());
                            student.put("dailyScore", g.getDailyScore());
                            student.put("finalScore", g.getFinalScore());
                            return student;
                        })
                        .collect(Collectors.toList()));
                result.add(courseInfo);
            }
        }
        
        return result;
    }

    @Transactional
    public Map<String, Object> autoGenerateMakeupExams() {
        logger.info("开始自动生成补考场次...");
        
        List<Map<String, Object>> failedCourses = getFailedCoursesList();
        logger.info("共有 {} 门课程需要安排补考", failedCourses.size());
        
        List<MakeupExam> createdExams = new ArrayList<>();
        int totalBatches = 0;
        
        for (Map<String, Object> courseInfo : failedCourses) {
            Long courseId = (Long) courseInfo.get("courseId");
            int studentCount = (int) courseInfo.get("failedCount");
            Long teacherId = (Long) courseInfo.get("teacherId");
            
            QueryWrapper<MakeupExam> existWrapper = new QueryWrapper<>();
            existWrapper.eq("course_id", courseId).eq("status", 1);
            if (makeupExamMapper.selectCount(existWrapper) > 0) {
                logger.info("课程ID: {} 已安排补考，跳过", courseId);
                continue;
            }
            
            Long originalClassroomId = findOriginalClassroom(courseId);
            
            Classroom classroom = originalClassroomId != null 
                ? classroomMapper.selectById(originalClassroomId) 
                : findAvailableClassroom();
            
            if (classroom == null) {
                logger.warn("课程ID: {} 没有找到可用教室", courseId);
                continue;
            }
            
            int capacity = classroom.getCapacity();
            int batches = (int) Math.ceil((double) studentCount / capacity);
            
            List<Map<String, Object>> failedStudents = (List<Map<String, Object>>) courseInfo.get("failedStudents");
            int studentIndex = 0;
            
            for (int batch = 1; batch <= batches; batch++) {
                int batchSize = Math.min(capacity, studentCount - studentIndex);
                
                MakeupExam exam = new MakeupExam();
                exam.setCourseId(courseId);
                exam.setClassroomId(classroom.getId());
                exam.setExamDate(LocalDate.now().plusWeeks(1));
                exam.setStartSection(1);
                exam.setEndSection(2);
                exam.setTotalStudents(batchSize);
                exam.setBatchNumber(batch);
                exam.setStatus(1);
                
                makeupExamMapper.insert(exam);
                createdExams.add(exam);
                
                for (int i = 0; i < batchSize && studentIndex < failedStudents.size(); i++, studentIndex++) {
                    Map<String, Object> student = failedStudents.get(studentIndex);
                    MakeupExamStudent mes = new MakeupExamStudent();
                    mes.setMakeupExamId(exam.getId());
                    mes.setStudentId((Long) student.get("studentId"));
                    mes.setCourseId(courseId);
                    mes.setOriginalScore((java.math.BigDecimal) student.get("originalScore"));
                    mes.setStatus(1);
                    makeupExamStudentMapper.insert(mes);
                }
                
                totalBatches++;
            }
            
            logger.info("课程ID: {} 安排了 {} 场补考，共 {} 人", courseId, batches, studentCount);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("createdExams", createdExams);
        result.put("totalCourses", failedCourses.size());
        result.put("totalBatches", totalBatches);
        
        logger.info("自动生成补考场次完成，共 {} 场", totalBatches);
        return result;
    }

    private Long findOriginalClassroom(Long courseId) {
        QueryWrapper<Schedule> scheduleWrapper = new QueryWrapper<>();
        scheduleWrapper.eq("course_id", courseId).eq("status", 1).last("LIMIT 1");
        Schedule schedule = scheduleMapper.selectOne(scheduleWrapper);
        return schedule != null ? schedule.getClassroomId() : null;
    }

    private Classroom findAvailableClassroom() {
        QueryWrapper<Classroom> classroomWrapper = new QueryWrapper<>();
        classroomWrapper.eq("status", 1).orderByAsc("capacity").last("LIMIT 1");
        return classroomMapper.selectOne(classroomWrapper);
    }

    public List<MakeupExam> getAllMakeupExams() {
        return makeupExamMapper.selectAllWithDetail();
    }

    public List<MakeupExam> getMakeupExamsByCourse(Long courseId) {
        return makeupExamMapper.selectByCourseIdWithDetail(courseId);
    }

    public List<MakeupExamStudent> getMakeupStudents(Long makeupExamId) {
        return makeupExamStudentMapper.selectByMakeupExamIdWithDetail(makeupExamId);
    }

    public List<MakeupExamStudent> getStudentMakeups(Long studentId) {
        return makeupExamStudentMapper.selectByStudentIdWithDetail(studentId);
    }

    @Transactional
    public boolean updateMakeupExamScore(Long makeupExamStudentId, java.math.BigDecimal makeupScore) {
        MakeupExamStudent mes = makeupExamStudentMapper.selectById(makeupExamStudentId);
        if (mes == null) {
            return false;
        }
        
        mes.setMakeupScore(makeupScore);
        mes.setIsPassed(makeupScore.compareTo(new java.math.BigDecimal("60")) >= 0 ? 1 : 0);
        
        return makeupExamStudentMapper.updateById(mes) > 0;
    }

    @Transactional
    public boolean cancelMakeupExam(Long makeupExamId) {
        QueryWrapper<MakeupExamStudent> studentWrapper = new QueryWrapper<>();
        studentWrapper.eq("makeup_exam_id", makeupExamId);
        makeupExamStudentMapper.delete(studentWrapper);
        
        MakeupExam exam = new MakeupExam();
        exam.setId(makeupExamId);
        exam.setStatus(0);
        return makeupExamMapper.updateById(exam) > 0;
    }

    public Page<MakeupExam> getMakeupExamPage(int page, int size, Long courseId) {
        Page<MakeupExam> pageParam = new Page<>(page, size);
        QueryWrapper<MakeupExam> queryWrapper = new QueryWrapper<>();
        
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        queryWrapper.eq("status", 1).orderByDesc("exam_date");
        
        return makeupExamMapper.selectPage(pageParam, queryWrapper);
    }
}
