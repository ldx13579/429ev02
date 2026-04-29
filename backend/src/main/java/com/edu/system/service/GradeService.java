package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.edu.system.dto.GradeDTO;
import com.edu.system.entity.Course;
import com.edu.system.entity.Grade;
import com.edu.system.entity.StudentCourse;
import com.edu.system.mapper.CourseMapper;
import com.edu.system.mapper.GradeMapper;
import com.edu.system.mapper.StudentCourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class GradeService {

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private StudentCourseMapper studentCourseMapper;

    @Autowired
    private CourseMapper courseMapper;

    private BigDecimal calculateGPA(BigDecimal totalScore) {
        if (totalScore == null) return null;
        
        double score = totalScore.doubleValue();
        if (score >= 90) return new BigDecimal("4.0");
        if (score >= 85) return new BigDecimal("3.7");
        if (score >= 82) return new BigDecimal("3.3");
        if (score >= 78) return new BigDecimal("3.0");
        if (score >= 75) return new BigDecimal("2.7");
        if (score >= 72) return new BigDecimal("2.3");
        if (score >= 68) return new BigDecimal("2.0");
        if (score >= 66) return new BigDecimal("1.7");
        if (score >= 64) return new BigDecimal("1.3");
        if (score >= 60) return new BigDecimal("1.0");
        return new BigDecimal("0.0");
    }

    private BigDecimal calculateTotalScore(BigDecimal dailyScore, BigDecimal finalScore) {
        if (dailyScore == null && finalScore == null) return null;
        
        BigDecimal dScore = dailyScore != null ? dailyScore : BigDecimal.ZERO;
        BigDecimal fScore = finalScore != null ? finalScore : BigDecimal.ZERO;
        
        return dScore.multiply(new BigDecimal("0.4")).add(fScore.multiply(new BigDecimal("0.6")))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isTeacherOfCourse(Long teacherId, Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return false;
        }
        return teacherId.equals(course.getTeacherId());
    }

    @Transactional
    public boolean saveGrade(GradeDTO gradeDTO, Long currentTeacherId) {
        if (currentTeacherId != null && !isTeacherOfCourse(currentTeacherId, gradeDTO.getCourseId())) {
            throw new RuntimeException("您不是该课程的任课教师，无法录入成绩");
        }

        QueryWrapper<Grade> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", gradeDTO.getStudentId())
                .eq("course_id", gradeDTO.getCourseId());
        Grade existGrade = gradeMapper.selectOne(queryWrapper);

        BigDecimal totalScore = calculateTotalScore(gradeDTO.getDailyScore(), gradeDTO.getFinalScore());
        BigDecimal gpa = totalScore != null ? calculateGPA(totalScore) : null;
        Integer isPassed = totalScore != null ? (totalScore.compareTo(new BigDecimal("60")) >= 0 ? 1 : 0) : null;

        if (existGrade == null) {
            Grade grade = new Grade();
            grade.setStudentCourseId(gradeDTO.getStudentCourseId());
            grade.setStudentId(gradeDTO.getStudentId());
            grade.setCourseId(gradeDTO.getCourseId());
            grade.setDailyScore(gradeDTO.getDailyScore());
            grade.setFinalScore(gradeDTO.getFinalScore());
            grade.setTotalScore(totalScore);
            grade.setGpa(gpa);
            grade.setIsPassed(isPassed);
            grade.setStatus(1);
            return gradeMapper.insert(grade) > 0;
        } else {
            existGrade.setDailyScore(gradeDTO.getDailyScore());
            existGrade.setFinalScore(gradeDTO.getFinalScore());
            existGrade.setTotalScore(totalScore);
            existGrade.setGpa(gpa);
            existGrade.setIsPassed(isPassed);
            existGrade.setStatus(1);
            return gradeMapper.updateById(existGrade) > 0;
        }
    }

    @Transactional
    public boolean submitGrades(Long courseId, Long currentTeacherId) {
        if (currentTeacherId != null && !isTeacherOfCourse(currentTeacherId, courseId)) {
            throw new RuntimeException("您不是该课程的任课教师，无法提交成绩");
        }

        UpdateWrapper<Grade> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("course_id", courseId).eq("status", 1).set("status", 2);
        return gradeMapper.update(null, updateWrapper) > 0;
    }

    public List<Grade> getStudentGrades(Long studentId) {
        return gradeMapper.selectByStudentIdWithCourse(studentId);
    }

    public List<Grade> getCourseGrades(Long courseId) {
        return gradeMapper.selectByCourseIdWithStudent(courseId);
    }

    public BigDecimal calculateGPA(Long studentId) {
        List<Grade> grades = gradeMapper.selectByStudentIdWithCourse(studentId);
        if (grades == null || grades.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalWeightedGPA = BigDecimal.ZERO;

        for (Grade grade : grades) {
            if (grade.getGpa() != null && grade.getCredits() != null) {
                totalCredits = totalCredits.add(grade.getCredits());
                totalWeightedGPA = totalWeightedGPA.add(grade.getGpa().multiply(grade.getCredits()));
            }
        }

        if (totalCredits.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return totalWeightedGPA.divide(totalCredits, 2, RoundingMode.HALF_UP);
    }

    public List<StudentCourse> getCourseStudentsWithoutGrade(Long courseId) {
        return studentCourseMapper.selectByCourseIdWithStudent(courseId);
    }
}
