package com.example.educationevaluation.service;

import com.example.educationevaluation.entity.Student;
import com.example.educationevaluation.repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(String studentId) {
        return studentRepository.findById(studentId);
    }

    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    public void deleteStudent(String studentId) {
        studentRepository.deleteById(studentId);
    }

    public Student findByStudentId(String studentId) {
        return studentRepository.findById(studentId).orElse(null);
    }

    /**
     * 查询所有学生
     */
    public List<Student> findAllStudents() {
        return studentRepository.findAll();
    }

    public void deleteStudentById(String studentId) {
        studentRepository.deleteById(studentId);
    }
}
