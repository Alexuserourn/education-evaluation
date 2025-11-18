package com.example.educationevaluation.controller;

import com.example.educationevaluation.entity.Student;
import com.example.educationevaluation.entity.StudentGrade;
import com.example.educationevaluation.service.StudentGradeService;
import com.example.educationevaluation.service.StudentService;
import com.example.educationevaluation.utils.StudentDataImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grades")
public class StudentGradeController {

    @Autowired
    private StudentGradeService studentGradeService;

    @Autowired
    private StudentService studentService;
    @PostMapping("/update")
    public ResponseEntity<String> updateStudentGrade(@RequestBody StudentGrade studentGrade) {
        studentGradeService.updateStudentGrade(studentGrade);
        return ResponseEntity.ok("成绩更新成功");
    }

    /**
     * 查询某个考试的所有学生成绩，并包含学生信息
     */
    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<Map<String, Object>>> getStudentGradesByExam(@PathVariable Integer examId) {
        // 先确保成绩表中有所有学生的数据
        studentGradeService.ensureStudentGradesExist(examId);

        // 查询所有该考试的成绩数据
        List<StudentGrade> grades = studentGradeService.findByExamId(examId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (StudentGrade grade : grades) {
            Student student = studentService.findByStudentId(grade.getStudentId());
            if (student != null) {
                Map<String, Object> gradeWithStudentInfo = new HashMap<>();
                gradeWithStudentInfo.put("studentId", student.getStudentId());
                gradeWithStudentInfo.put("studentName", student.getStudentName());
                gradeWithStudentInfo.put("className", student.getClassName());
                gradeWithStudentInfo.put("collegeName", student.getCollegeName());
                gradeWithStudentInfo.put("gradeYear", student.getGradeYear());
                gradeWithStudentInfo.put("classScore", grade.getClassScore());
                gradeWithStudentInfo.put("labScore", grade.getLabScore());
                gradeWithStudentInfo.put("projectScore", grade.getProjectScore());
                result.add(gradeWithStudentInfo);
            }
        }

        return ResponseEntity.ok(result);
    }
}
