package com.example.educationevaluation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "teachers")
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer teacherId;  // 教师ID（主键自增）

    @Column(nullable = false)
    private String teacherName; // 教师姓名

    @Column(nullable = false, unique = true)
    private String teacherAccount; // 教师账号（唯一）

    @Column(nullable = false)
    private String teacherPassword; // 教师密码
}
