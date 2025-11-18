package com.example.educationevaluation.service;

import com.example.educationevaluation.entity.ExamAnswer;
import com.example.educationevaluation.repository.ExamAnswerRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ExamAnswerService {

    private final ExamAnswerRepository repository;

    // 更新评分的方法
    public void submitScore(Integer answerId, Integer score) {
        // 查找对应的考试答案记录
        ExamAnswer examAnswer = repository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("ExamAnswer not found with id: " + answerId));

        // 更新评分
        examAnswer.setScore(score);

        // 保存更新后的记录
        repository.save(examAnswer);
    }
    public ExamAnswerService(ExamAnswerRepository repository) {
        this.repository = repository;
    }

    public List<ExamAnswer> getAllExamAnswers() {
        return repository.findAll();
    }

    public Optional<ExamAnswer> getExamAnswerById(Integer id) {
        return repository.findById(id);
    }



    public ExamAnswer saveExamAnswer(ExamAnswer examAnswer) {
        return repository.save(examAnswer);
    }

    public void deleteExamAnswer(Integer id) {
        repository.deleteById(id);
    }

    public ExamAnswer save(ExamAnswer examAnswer) {
        return repository.save(examAnswer);
    }

    // 根据学生ID和试卷题目ID查询是否存在该数据
    public boolean existsByStudentIdAndExamPaperQuestionId(String studentId, Integer examPaperQuestionId) {
        return repository.existsByStudentIdAndExamPaperQuestionId(studentId, examPaperQuestionId);
    }
}
