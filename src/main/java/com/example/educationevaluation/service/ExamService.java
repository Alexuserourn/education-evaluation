package com.example.educationevaluation.service;

import com.example.educationevaluation.entity.Exam;
import com.example.educationevaluation.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
@Service
public class ExamService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Exam saveExam(Exam exam) {
        return examRepository.save(exam);
    }

    public Exam updateExam(Integer id, Exam exam) {
        // 获取现有考试信息
        Exam existingExam = examRepository.findById(id).orElseThrow(() -> new RuntimeException("Exam not found"));

        // 更新考试的其他字段
        existingExam.setSubjectName(exam.getSubjectName());
        existingExam.setStartTime(exam.getStartTime());
        existingExam.setEndTime(exam.getEndTime());

        // 更新 teacherId 字段
        existingExam.setTeacherId(exam.getTeacherId());

        // 保存并返回更新后的考试
        return examRepository.save(existingExam);
    }

    public void deleteExam(Integer id) {
        examRepository.deleteById(id);
    }

    public Exam findExamByName(String name) {
        return examRepository.findTopBySubjectNameContaining(name);
    }

    public List<Map<String, Object>> getStudentExamScores(int examId) {
        // SQL 查询
        String sql = "SELECT sg.student_id, sg.class_score, sg.lab_score, sg.project_score, " +
                "ea.exam_paper_question_id, ea.score AS question_score " +
                "FROM student_grades sg " +
                "JOIN exam_answers ea ON sg.student_id = ea.student_id " +
                "JOIN exam_paper_questions epq ON ea.exam_paper_question_id = epq.id " +
                "WHERE sg.exam_id = ? " +
                "AND sg.class_score IS NOT NULL " +
                "AND sg.lab_score IS NOT NULL " +
                "AND sg.project_score IS NOT NULL " +
                "AND ea.score IS NOT NULL";

        // 查询数据库
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, examId);

        // 处理数据，按照 student_id 分组
        Map<String, Map<String, Object>> studentMap = new LinkedHashMap<>();

        for (Map<String, Object> row : result) {
            String studentId = (String) row.get("student_id");
            int classScore = (int) row.get("class_score");
            int labScore = (int) row.get("lab_score");
            int projectScore = (int) row.get("project_score");
            int questionId = (int) row.get("exam_paper_question_id");
            int questionScore = ((Number) row.get("question_score")).intValue();

            // 如果 studentMap 里没有该学生，初始化结构
            studentMap.putIfAbsent(studentId, new HashMap<>());
            Map<String, Object> studentData = studentMap.get(studentId);

            // 设置基本信息
            studentData.put("student_id", studentId);
            studentData.put("class_score", classScore);
            studentData.put("lab_score", labScore);
            studentData.put("project_score", projectScore);

            // 处理 scores 数组
            List<Map<String, Object>> scoresList = (List<Map<String, Object>>) studentData.computeIfAbsent("scores", k -> new ArrayList<>());
            scoresList.add(Map.of("exam_paper_question_id", questionId, "question_score", questionScore));
        }

        // 转换为 JSON 结构（List）
        return new ArrayList<>(studentMap.values());
    }
}
