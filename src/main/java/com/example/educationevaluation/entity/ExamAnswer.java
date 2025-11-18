package com.example.educationevaluation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "exam_answers")
public class ExamAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "answer_id")
    private Integer answerId; // 答案 ID

    @Column(name = "student_id", nullable = false)
    private String studentId; // 学生 ID

    @Column(name = "exam_paper_question_id", nullable = false)
    private Integer examPaperQuestionId; // 试卷题目 ID

    @Column(name = "student_answer", nullable = false, columnDefinition = "TEXT")
    private String studentAnswer; // 学生答案

    @Column(name = "score", nullable = true)
    private Integer score; // 该题得分（可为空）
}