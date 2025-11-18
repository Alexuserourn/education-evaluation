package com.example.educationevaluation.repository;

import com.example.educationevaluation.entity.ExamPaperQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamPaperQuestionRepository extends JpaRepository<ExamPaperQuestion, Integer> {

    /**
     * 根据考试ID检查是否存在试卷
     * @param examId 考试ID
     * @return 如果存在返回 true，否则返回 false
     */
    boolean existsByExamId(Integer examId);

    List<ExamPaperQuestion> findByExamId(Integer examId);
}

