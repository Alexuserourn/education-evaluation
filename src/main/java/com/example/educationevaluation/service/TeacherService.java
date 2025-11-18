package com.example.educationevaluation.service;

import com.example.educationevaluation.entity.Teacher;
import com.example.educationevaluation.repository.TeacherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TeacherService {

    @Autowired
    private TeacherRepository teacherRepository;

    public Teacher findByTeacherAccount(String account) {
        return teacherRepository.findByTeacherAccount(account);
    }

    public Teacher getTeacherByName(String name) {
        return teacherRepository.findByTeacherName(name);
    }
    public Teacher getTeacherById(Integer teacherId) {
        return teacherRepository.findById(teacherId).orElse(null);
    }

}
