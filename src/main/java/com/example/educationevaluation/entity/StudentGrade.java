package com.example.educationevaluation.entity;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Data
@Table(name = "student_grades")
public class StudentGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id; // 自增 ID

    @Column(name = "student_id", nullable = false)
    private String studentId; // 直接存储学生 ID

    @Column(name = "exam_id", nullable = false)
    private Integer examId; // 直接存储考试 ID

    @Column(name = "class_score")
    private Integer classScore; // 课堂成绩

    @Column(name = "lab_score")
    private Integer labScore; // 实验成绩

    @Column(name = "project_score")
    private Integer projectScore; // 大作业成绩
}