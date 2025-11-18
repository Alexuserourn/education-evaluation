package com.example.educationevaluation.service;

import com.example.educationevaluation.controller.ExamPaperQuestionController;
import com.example.educationevaluation.entity.ExamPaperQuestion;
import com.example.educationevaluation.repository.ExamPaperQuestionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamPaperQuestionService {

    private final ExamPaperQuestionRepository examPaperQuestionRepository;

    /**
     * 根据考试ID查询是否已经存在试卷
     * @param examId 考试ID
     * @return 如果存在试卷返回 true，否则返回 false
     */
    public boolean existsByExamId(Integer examId) {
        return examPaperQuestionRepository.existsByExamId(examId);
    }

    /**
     * 保存发布的试卷题目
     * @param examPaperQuestions 要保存的题目列表
     */
    public void saveExamPaperQuestions(List<ExamPaperQuestionController.ExamPaperQuestionDTO> examPaperQuestions) {
        // 将DTO转换为实体类并保存
        List<ExamPaperQuestion> examPaperQuestionList = examPaperQuestions.stream()
                .map(dto -> {
                    ExamPaperQuestion examPaperQuestion = new ExamPaperQuestion();
                    examPaperQuestion.setExamId(dto.getExamId());
                    examPaperQuestion.setQuestionId(dto.getQuestionId());
                    examPaperQuestion.setQuestionNumber(dto.getSequence());
                    return examPaperQuestion;
                })
                .collect(Collectors.toList());

        // 批量保存数据
        examPaperQuestionRepository.saveAll(examPaperQuestionList);
    }

    /**
     * 根据考试ID查询所有试卷题目
     * @param examId 考试ID
     * @return 返回所有试卷题目
     */
    public List<ExamPaperQuestion> findByExamId(Integer examId) {
        return examPaperQuestionRepository.findByExamId(examId);
    }


    public ExamPaperQuestion findById(Integer examPaperQuestionId) {
        return examPaperQuestionRepository.findById(examPaperQuestionId)
                .orElseThrow(() -> new EntityNotFoundException("ExamPaperQuestion not found with ID: " + examPaperQuestionId));
    }
}

