package com.example.educationevaluation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "exam_paper_questions")
public class ExamPaperQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;  // 自增 ID

    @Column(name = "question_number", nullable = false, length = 10)
    private String questionNumber;  // 题目序号

    @Column(name = "exam_id", nullable = false)
    private Integer examId;  // 直接存储考试 ID

    @Column(name = "question_id", nullable = false)
    private Integer questionId;  // 直接存储题目 ID
}

