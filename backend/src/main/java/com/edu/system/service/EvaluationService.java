package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.Evaluation;
import com.edu.system.entity.Grade;
import com.edu.system.entity.SelectCourseConfig;
import com.edu.system.entity.StudentCourse;
import com.edu.system.mapper.EvaluationMapper;
import com.edu.system.mapper.GradeMapper;
import com.edu.system.mapper.SelectCourseConfigMapper;
import com.edu.system.mapper.StudentCourseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EvaluationService {

    private static final Logger logger = LoggerFactory.getLogger(EvaluationService.class);

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private SelectCourseConfigMapper selectCourseConfigMapper;

    public String getCurrentSemester() {
        QueryWrapper<SelectCourseConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1).orderByDesc("create_time").last("LIMIT 1");
        SelectCourseConfig config = selectCourseConfigMapper.selectOne(queryWrapper);
        if (config != null && config.getSemester() != null) {
            return config.getSemester();
        }
        return "2024-2025-2";
    }

    public List<Evaluation> getEvaluationsByTeacher(Long teacherId) {
        return evaluationMapper.selectByTeacherIdWithDetail(teacherId);
    }

    public List<Evaluation> getEvaluationsByStudent(Long studentId) {
        return evaluationMapper.selectByStudentIdWithDetail(studentId);
    }

    public Double getTeacherAvgScore(Long teacherId) {
        return evaluationMapper.selectAvgScoreByTeacherId(teacherId);
    }

    public Page<Evaluation> getEvaluationPage(int page, int size, Long teacherId, Long courseId, String semester) {
        Page<Evaluation> pageParam = new Page<>(page, size);
        QueryWrapper<Evaluation> queryWrapper = new QueryWrapper<>();
        
        if (teacherId != null) {
            queryWrapper.eq("teacher_id", teacherId);
        }
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        if (semester != null && !semester.isEmpty()) {
            queryWrapper.eq("semester", semester);
        }
        queryWrapper.eq("status", 1).orderByDesc("create_time");
        
        return evaluationMapper.selectPage(pageParam, queryWrapper);
    }

    public List<StudentCourse> getEvaluableCourses(Long studentId) {
        String currentSemester = getCurrentSemester();
        logger.info("查询可评价课程 - 学生ID: {}, 当前学期: {}", studentId, currentSemester);
        
        QueryWrapper<Grade> gradeWrapper = new QueryWrapper<>();
        gradeWrapper.eq("student_id", studentId)
                   .eq("status", 2);
        List<Grade> grades = gradeMapper.selectList(gradeWrapper);
        
        List<Long> gradedCourseIds = grades.stream()
                .map(Grade::getCourseId)
                .distinct()
                .toList();
        
        QueryWrapper<Evaluation> evalWrapper = new QueryWrapper<>();
        evalWrapper.eq("student_id", studentId)
                  .eq("semester", currentSemester);
        List<Evaluation> evaluations = evaluationMapper.selectList(evalWrapper);
        
        List<Long> evaluatedCourseIds = evaluations.stream()
                .map(Evaluation::getCourseId)
                .toList();
        
        List<Long> evaluableCourseIds = gradedCourseIds.stream()
                .filter(id -> !evaluatedCourseIds.contains(id))
                .toList();
        
        if (evaluableCourseIds.isEmpty()) {
            logger.info("学生ID: {} 没有可评价的课程", studentId);
            return List.of();
        }
        
        return studentCourseMapper.selectByCourseIdWithStudent(evaluableCourseIds.get(0))
                .stream()
                .filter(sc -> evaluableCourseIds.contains(sc.getCourseId()))
                .toList();
    }

    @Transactional
    public boolean submitEvaluation(Evaluation evaluation, Long studentId) {
        String currentSemester = getCurrentSemester();
        evaluation.setSemester(currentSemester);
        
        logger.info("学生ID: {} 提交评价 - 课程ID: {}, 学期: {}", studentId, evaluation.getCourseId(), currentSemester);
        
        QueryWrapper<Evaluation> existWrapper = new QueryWrapper<>();
        existWrapper.eq("student_id", studentId)
                   .eq("course_id", evaluation.getCourseId())
                   .eq("semester", currentSemester);
        Evaluation existEvaluation = evaluationMapper.selectOne(existWrapper);
        
        if (evaluation.getScore() < 1 || evaluation.getScore() > 5) {
            throw new RuntimeException("评分必须在1-5分之间");
        }
        
        if (existEvaluation != null) {
            existEvaluation.setScore(evaluation.getScore());
            existEvaluation.setContent(evaluation.getContent());
            existEvaluation.setUpdateTime(LocalDateTime.now());
            logger.info("更新已有评价 - 评价ID: {}", existEvaluation.getId());
            return evaluationMapper.updateById(existEvaluation) > 0;
        }
        
        evaluation.setStudentId(studentId);
        evaluation.setStatus(1);
        evaluation.setCreateTime(LocalDateTime.now());
        
        logger.info("创建新评价 - 学生ID: {}, 课程ID: {}", studentId, evaluation.getCourseId());
        return evaluationMapper.insert(evaluation) > 0;
    }

    @Transactional
    public boolean deleteEvaluation(Long id) {
        Evaluation evaluation = new Evaluation();
        evaluation.setId(id);
        evaluation.setStatus(0);
        return evaluationMapper.updateById(evaluation) > 0;
    }
}
