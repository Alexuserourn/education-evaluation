package com.example.educationevaluation.service;

import com.example.educationevaluation.entity.GradingPageDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GradingPageService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<GradingPageDTO> getGradingPageByExamId(Integer examId) {
        String sql = "SELECT " +
                "ea.answer_id, " +
                "ea.student_answer, " +
                "epq.question_number, " +
                "eq.question_content, " +
                "eq.correct_answer, " +
                "eq.score " +
                "FROM exam_answers ea " +
                "JOIN exam_paper_questions epq ON ea.exam_paper_question_id = epq.id " +
                "JOIN exam_questions eq ON epq.question_id = eq.question_id " +
                "WHERE epq.exam_id = ? " +
                "AND ea.score IS NULL";

        // 使用 RowMapper 将查询结果封装为 DTO
        return jdbcTemplate.query(sql, new Object[]{examId}, (rs, rowNum) -> {
            Integer answerId = rs.getInt("answer_id");
            String studentAnswer = rs.getString("student_answer");
            String questionNumber = rs.getString("question_number");
            String questionContent = rs.getString("question_content");
            String correctAnswer = rs.getString("correct_answer");
            Integer score = rs.getInt("score");

            return new GradingPageDTO(answerId, studentAnswer, questionNumber, questionContent, correctAnswer, score);
        });
    }

}

