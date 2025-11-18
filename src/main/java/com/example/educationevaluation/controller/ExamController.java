package com.example.educationevaluation.controller;

import com.example.educationevaluation.entity.Exam;
import com.example.educationevaluation.entity.Teacher;
import com.example.educationevaluation.service.ExamService;
import com.example.educationevaluation.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    @Autowired
    private ExamService examService;

    @Autowired
    private TeacherService teacherService;

    @GetMapping("/{examId}/scores")
    public List<Map<String, Object>> getExamScores(@PathVariable int examId) {
        return examService.getStudentExamScores(examId);
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchExam(@RequestParam String name) {
        Exam exam = examService.findExamByName(name);
        if (exam != null) {
            return ResponseEntity.ok(Collections.singletonMap("id", exam.getExamId()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到考试");
        }
    }

    // 获取所有考试
    @GetMapping
    public List<Exam> getAllExams() {
        return examService.getAllExams();
    }

    // 根据ID删除考试
    @DeleteMapping("/{id}")
    public void deleteExam(@PathVariable Integer id) {
        examService.deleteExam(id);
    }

    // 添加新考试
    @PostMapping
    public Exam addExam(@RequestBody Exam exam) {
        return examService.saveExam(exam);
    }

    // 修改考试
    @PutMapping("/{id}")
    public Exam updateExam(@PathVariable Integer id, @RequestBody Exam exam) {
        return examService.updateExam(id, exam);
    }

    // 根据教师姓名查询教师
    @GetMapping("/teachers/search")
    public Teacher getTeacherByName(@RequestParam String name) {
        return teacherService.getTeacherByName(name);
    }

    // 根据教师ID查询教师姓名
    @GetMapping("/teachers/{id}")
    public String getTeacherNameById(@PathVariable Integer id) {
        Teacher teacher = teacherService.getTeacherById(id);  // 获取教师对象
        return teacher != null ? teacher.getTeacherName() : null; // 返回教师姓名，如果未找到返回null
    }
}