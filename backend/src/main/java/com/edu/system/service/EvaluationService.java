package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.Evaluation;
import com.edu.system.entity.Grade;
import com.edu.system.entity.StudentCourse;
import com.edu.system.entity.User;
import com.edu.system.mapper.EvaluationMapper;
import com.edu.system.mapper.GradeMapper;
import com.edu.system.mapper.StudentCourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EvaluationService {

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Autowired
    private GradeMapper gradeMapper;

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

    public List<StudentCourse> getEvaluableCourses(Long studentId, String semester) {
        QueryWrapper<Grade> gradeWrapper = new QueryWrapper<>();
        gradeWrapper.eq("student_id", studentId)
                   .eq("status", 2);
        if (semester != null && !semester.isEmpty()) {
        }
        List<Grade> grades = gradeMapper.selectList(gradeWrapper);
        
        List<Long> gradedCourseIds = grades.stream()
                .map(Grade::getCourseId)
                .toList();
        
        QueryWrapper<Evaluation> evalWrapper = new QueryWrapper<>();
        evalWrapper.eq("student_id", studentId)
                  .eq("semester", semester != null ? semester : "2024-2025-2");
        List<Evaluation> evaluations = evaluationMapper.selectList(evalWrapper);
        
        List<Long> evaluatedCourseIds = evaluations.stream()
                .map(Evaluation::getCourseId)
                .toList();
        
        List<Long> evaluableCourseIds = gradedCourseIds.stream()
                .filter(id -> !evaluatedCourseIds.contains(id))
                .toList();
        
        if (evaluableCourseIds.isEmpty()) {
            return List.of();
        }
        
        return studentCourseMapper.selectByCourseIdWithStudent(evaluableCourseIds.get(0))
                .stream()
                .filter(sc -> evaluableCourseIds.contains(sc.getCourseId()))
                .toList();
    }

    @Transactional
    public boolean submitEvaluation(Evaluation evaluation, Long studentId) {
        QueryWrapper<Evaluation> existWrapper = new QueryWrapper<>();
        existWrapper.eq("student_id", studentId)
                   .eq("course_id", evaluation.getCourseId())
                   .eq("semester", evaluation.getSemester());
        if (evaluationMapper.selectOne(existWrapper) != null) {
            throw new RuntimeException("您已对该课程进行过评价");
        }

        if (evaluation.getScore() < 1 || evaluation.getScore() > 5) {
            throw new RuntimeException("评分必须在1-5分之间");
        }

        evaluation.setStudentId(studentId);
        evaluation.setStatus(1);
        evaluation.setCreateTime(LocalDateTime.now());
        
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
