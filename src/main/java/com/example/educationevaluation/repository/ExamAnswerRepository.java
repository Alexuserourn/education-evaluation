package com.example.educationevaluation.repository;

import com.example.educationevaluation.entity.ExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Integer> {

    // 根据studentId和examPaperQuestionId判断是否存在对应记录
    boolean existsByStudentIdAndExamPaperQuestionId(String studentId, Integer examPaperQuestionId);

}
