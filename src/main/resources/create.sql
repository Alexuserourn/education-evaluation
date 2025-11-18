# -- 创建数据库（数据库名称可以自定义，例如 education_evaluation）
# CREATE DATABASE IF NOT EXISTS education_evaluation CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用该数据库
USE education_evaluation;

-- 创建学生表
CREATE TABLE students (
                          student_id VARCHAR(20) PRIMARY KEY COMMENT '学生学号',
                          student_name VARCHAR(50) NOT NULL COMMENT '学生姓名',
                          college_name VARCHAR(100) NOT NULL COMMENT '学院名称',
                          class_name VARCHAR(100) NOT NULL COMMENT '班级名称',
                          grade_year VARCHAR(100) NOT NULL COMMENT '年级',
                          password VARCHAR(255) NOT NULL COMMENT '学生密码'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

CREATE TABLE teachers (
                          teacher_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '教师 ID',
                          teacher_name VARCHAR(50) NOT NULL COMMENT '教师姓名',
                          teacher_account VARCHAR(50) UNIQUE NOT NULL COMMENT '教师账号',
                          teacher_password VARCHAR(255) NOT NULL COMMENT '密码'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师信息表';


INSERT INTO teachers (teacher_name, teacher_account, teacher_password)
VALUES
    ('张老师', 'zhang123', 'password123'),
    ('李老师', 'li456', 'password456');

CREATE TABLE exam_questions (
                                question_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '题目 ID',
                                question_content TEXT NOT NULL COMMENT '题目内容',
                                question_type ENUM('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'FILL_IN_THE_BLANK', 'SUBJECTIVE') NOT NULL COMMENT '题目类型',
                                correct_answer TEXT NOT NULL COMMENT '正确答案（字符串存储）',
                                score INT UNSIGNED NOT NULL COMMENT '题目分值'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库表';


CREATE TABLE exams (
                       exam_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '考试 ID',
                       subject_name VARCHAR(100) NOT NULL COMMENT '考试科目名称',
                       teacher_id INT NOT NULL COMMENT '授课教师 ID',
                       start_time DATETIME NOT NULL COMMENT '考试开始时间',
                       end_time DATETIME NOT NULL COMMENT '考试结束时间',
                       FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

CREATE TABLE exam_paper_questions (
                                      id INT AUTO_INCREMENT PRIMARY KEY COMMENT '自增 ID',
                                      question_number VARCHAR(10) NOT NULL COMMENT '题目序号（字符串）',
                                      exam_id INT NOT NULL COMMENT '考试 ID',
                                      question_id INT NOT NULL COMMENT '题目 ID',
                                      FOREIGN KEY (exam_id) REFERENCES exams(exam_id) ON DELETE CASCADE,
                                      FOREIGN KEY (question_id) REFERENCES exam_questions(question_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目关联表';

CREATE TABLE exam_answers (
                              answer_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '答案 ID',
                              student_id VARCHAR(20) NOT NULL COMMENT '学生 ID',
                              exam_paper_question_id INT NOT NULL COMMENT '试卷题目表 ID',
                              student_answer TEXT NOT NULL COMMENT '学生答案',
                              score INT UNSIGNED NULL COMMENT '该题得分（可为空）适用于等待教师评分',
                              FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
                              FOREIGN KEY (exam_paper_question_id) REFERENCES exam_paper_questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生答题情况表';

CREATE TABLE student_grades (
                                id INT AUTO_INCREMENT PRIMARY KEY COMMENT '自增 ID',
                                student_id VARCHAR(20) NOT NULL COMMENT '学生 ID',
                                exam_id INT NOT NULL COMMENT '考试 ID',
                                class_score TINYINT UNSIGNED COMMENT '课堂成绩 (0-100)',
                                lab_score TINYINT UNSIGNED COMMENT '实验成绩 (0-100)',
                                project_score TINYINT UNSIGNED  COMMENT '大作业成绩 (0-100)',
                                FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
                                FOREIGN KEY (exam_id) REFERENCES exams(exam_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生平时成绩表';
