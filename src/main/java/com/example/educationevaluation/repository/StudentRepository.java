package com.example.educationevaluation.repository;

import com.example.educationevaluation.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, String> {
}
