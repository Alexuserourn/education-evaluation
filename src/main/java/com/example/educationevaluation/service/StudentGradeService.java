package com.example.educationevaluation.service;

import com.example.educationevaluation.entity.Student;
import com.example.educationevaluation.entity.StudentGrade;
import com.example.educationevaluation.repository.StudentGradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import com.example.educationevaluation.entity.GradingPageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class StudentGradeService {
    @Autowired
    private StudentGradeRepository studentGradeRepository;

    @Autowired
    private StudentService studentService;


    public void updateStudentGrade(StudentGrade updatedGrade) {
        StudentGrade existingGrade = studentGradeRepository.findByStudentIdAndExamId(updatedGrade.getStudentId(), updatedGrade.getExamId());
        if (existingGrade != null) {
            existingGrade.setClassScore(updatedGrade.getClassScore());
            existingGrade.setLabScore(updatedGrade.getLabScore());
            existingGrade.setProjectScore(updatedGrade.getProjectScore());
            studentGradeRepository.save(existingGrade);
        } else {
            studentGradeRepository.save(updatedGrade);
        }
    }

    /**
     * 确保所有学生的成绩记录存在，如果不存在则插入
     */
    public void ensureStudentGradesExist(Integer examId) {
        // 查询所有学生
        List<Student> allStudents = studentService.findAllStudents();

        for (Student student : allStudents) {
            String studentId = student.getStudentId();
            // 检查 StudentGrade 是否已存在
            boolean exists = studentGradeRepository.existsByStudentIdAndExamId(studentId, examId);
            if (!exists) {
                // 插入新的 StudentGrade 记录
                StudentGrade newGrade = new StudentGrade();
                newGrade.setStudentId(studentId);
                newGrade.setExamId(examId);
                newGrade.setClassScore(null);  // 课堂成绩为空
                newGrade.setLabScore(null);    // 实验成绩为空
                newGrade.setProjectScore(null);// 大作业成绩为空
                studentGradeRepository.save(newGrade);
            }
        }
    }

    private final StudentGradeRepository repository;

    public StudentGradeService(StudentGradeRepository repository) {
        this.repository = repository;
    }

    public List<StudentGrade> getAllStudentGrades() {
        return repository.findAll();
    }

    public Optional<StudentGrade> getStudentGradeById(Integer id) {
        return repository.findById(id);
    }


    public StudentGrade saveStudentGrade(StudentGrade studentGrade) {
        return repository.save(studentGrade);
    }

    public void deleteStudentGrade(Integer id) {
        repository.deleteById(id);
    }

    public List<StudentGrade> findByExamId(Integer examId) {
        return repository.findByExamId(examId);
    }
}
