package com.example.educationevaluation.service;

import com.example.educationevaluation.entity.ExamQuestion;
import com.example.educationevaluation.repository.ExamQuestionRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ExamQuestionService {

    private final ExamQuestionRepository repository;

    public ExamQuestionService(ExamQuestionRepository repository) {
        this.repository = repository;
    }

    public List<ExamQuestion> getAllQuestions() {
        return repository.findAll();
    }

    public Optional<ExamQuestion> getQuestionById(Integer id) {
        return repository.findById(id);
    }

    public ExamQuestion saveQuestion(ExamQuestion question) {
        return repository.save(question);
    }

    public void deleteQuestion(Integer id) {
        repository.deleteById(id);
    }

    // 更新题目
    public ExamQuestion updateQuestion(Integer id, ExamQuestion question) {
        if (repository.existsById(id)) {
            question.setId(id); // 保持ID不变
            return repository.save(question);
        }
        throw new RuntimeException("Question not found");
    }

    /**
     * 根据题目ID查询题目信息
     * @param questionId 题目ID
     * @return 返回题目信息
     */
    public ExamQuestion findById(Integer questionId) {
        return repository.findById(questionId).orElse(null);  // 如果没有找到，返回null
    }
}
