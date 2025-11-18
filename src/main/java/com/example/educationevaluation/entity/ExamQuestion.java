package com.example.educationevaluation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "exam_questions")
public class ExamQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "question_id")
    private Integer id;  // 题目 ID

    @Column(name = "question_content", nullable = false, columnDefinition = "TEXT")
    private String content;  // 题目内容

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionType type;  // 题目类型（枚举）

    @Column(name = "correct_answer", nullable = false, columnDefinition = "TEXT")
    private String correctAnswer;  // 正确答案（字符串存储）

    @Column(name = "score", nullable = false)
    private Integer score;  // 题目分值

    public enum QuestionType {
        SINGLE_CHOICE, // 单选
        MULTIPLE_CHOICE, // 多选
        TRUE_FALSE, // 判断
        FILL_IN_THE_BLANK, // 填空
        SUBJECTIVE // 主观
    }
}
