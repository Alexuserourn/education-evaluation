package com.example.educationevaluation.repository;

import com.example.educationevaluation.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Integer> {
    Teacher findByTeacherAccount(String account);

    Teacher findByTeacherName(String name);
}
