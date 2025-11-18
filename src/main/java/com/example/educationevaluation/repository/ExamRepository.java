package com.example.educationevaluation.repository;

import com.example.educationevaluation.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Integer> {

    Exam findTopBySubjectNameContaining(String name);
}
