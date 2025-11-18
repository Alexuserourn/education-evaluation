package com.example.educationevaluation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "students")
public class Student {
    @Id
    private String studentId;  // 学号

    @Column(nullable = false)
    private String studentName; // 学生姓名

    @Column(nullable = false)
    private String collegeName; // 学院名称

    @Column(nullable = false)
    private String className; // 班级名称

    @Column(nullable = false)
    private String gradeYear; // 年级

    @Column(nullable = false)
    private String password; // 学生密码
}
