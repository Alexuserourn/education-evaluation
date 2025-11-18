package com.example.educationevaluation.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "exams")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exam_id")
    private Integer examId;  // 考试 ID

    @Column(name = "subject_name", nullable = false, length = 100)
    private String subjectName;  // 考试科目名称

    @Column(name = "teacher_id", nullable = false)
    private Integer teacherId;  // 教师 ID，替代 teacher 字段

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;  // 考试开始时间

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;  // 考试结束时间
}

