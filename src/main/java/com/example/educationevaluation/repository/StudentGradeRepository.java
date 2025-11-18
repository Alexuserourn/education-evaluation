package com.example.educationevaluation.repository;

import com.example.educationevaluation.entity.StudentGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudentGradeRepository extends JpaRepository<StudentGrade, Integer> {
    List<StudentGrade> findByExamId(Integer examId);

    boolean existsByStudentIdAndExamId(String studentId, Integer examId);

    StudentGrade findByStudentIdAndExamId(String studentId, Integer examId);
}
