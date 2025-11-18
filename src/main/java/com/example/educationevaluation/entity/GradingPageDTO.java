package com.example.educationevaluation.entity;

import lombok.Getter;


@Getter
public class GradingPageDTO {

    // Getters and Setters
    private Integer answerId;
    private String studentAnswer;
    private String questionNumber;
    private String questionContent;
    private String correctAnswer;
    private Integer score;

    // Constructor
    public GradingPageDTO(Integer answerId, String studentAnswer, String questionNumber,
                          String questionContent, String correctAnswer, Integer score) {
        this.answerId = answerId;
        this.studentAnswer = studentAnswer;
        this.questionNumber = questionNumber;
        this.questionContent = questionContent;
        this.correctAnswer = correctAnswer;
        this.score = score;
    }

    public void setAnswerId(Integer answerId) {
        this.answerId = answerId;
    }

    public void setStudentAnswer(String studentAnswer) {
        this.studentAnswer = studentAnswer;
    }

    public void setQuestionNumber(String questionNumber) {
        this.questionNumber = questionNumber;
    }

    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public void setScore(Integer score) {
        this.score = score;
    }
}
