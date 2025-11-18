package com.example.educationevaluation.controller;

import com.example.educationevaluation.entity.Student;
import com.example.educationevaluation.entity.Teacher;
import com.example.educationevaluation.service.StudentService;
import com.example.educationevaluation.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private StudentService studentService;  //  StudentService 依赖

    @GetMapping("/download-template")
    public ResponseEntity<FileSystemResource> downloadTemplate() {
        String filePath = "D:\\xiangmu\\education-evaluation\\src\\main\\resources\\word.docx";
        File file = new File(filePath);

        if (file.exists()) {
            FileSystemResource resource = new FileSystemResource(file);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=" + file.getName())
                    .header("Content-Type", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .header("Expires", "0")
                    .body(resource);
        } else {
            return ResponseEntity.notFound().build();  // 文件未找到
        }
    }

    @GetMapping("/download-enhanced-template")
    public ResponseEntity<FileSystemResource> downloadEnhancedTemplate() {
        String filePath = "D:\\xiangmu\\education-evaluation\\src\\main\\resources\\enhanced_template.docx";
        File file = new File(filePath);

        if (file.exists()) {
            FileSystemResource resource = new FileSystemResource(file);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=enhanced_template.docx")
                    .header("Content-Type", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .header("Expires", "0")
                    .body(resource);
        } else {
            // 如果增强模板不存在，返回普通模板
            return downloadTemplate();
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Student> getStudentInfo(@PathVariable String studentId) {
        Student student = studentService.findByStudentId(studentId);
        if (student != null) {
            return ResponseEntity.ok(student);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    // 接口：获取所有学生信息
    @GetMapping("/students")
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    // 教师登录接口
    @PostMapping("/login/teacher")
    public ResponseEntity<String> loginTeacher(@RequestBody Teacher loginDetails) {
        // 获取传入的账号和密码
        String account = loginDetails.getTeacherAccount();
        String password = loginDetails.getTeacherPassword();

        // 调用service层的方法进行验证
        Teacher teacher = teacherService.findByTeacherAccount(account);

        // 检查账号是否存在
        if (teacher == null) {
            return ResponseEntity.badRequest().body("账号不存在");
        }

        // 检查密码是否匹配
        if (!teacher.getTeacherPassword().equals(password)) {
            return ResponseEntity.badRequest().body("密码错误");
        }

        // 如果账号和密码验证成功，返回成功信息
        return ResponseEntity.ok("教师登录成功");
    }

    // 学生登录接口
    @PostMapping("/login/student")
    public ResponseEntity<String> loginStudent(@RequestBody Student loginDetails) {
        // 获取传入的学生账号和密码
        String account = loginDetails.getStudentId();
        String password = loginDetails.getPassword();

        // 调用service层的方法进行验证
        Student student = studentService.findByStudentId(account);

        // 检查账号是否存在
        if (student == null) {
            return ResponseEntity.badRequest().body("账号不存在");
        }

        // 检查密码是否匹配
        if (!student.getPassword().equals(password)) {
            return ResponseEntity.badRequest().body("密码错误");
        }

        // 如果账号和密码验证成功，返回成功信息
        return ResponseEntity.ok("学生登录成功");
    }

    //Added Code
    // 新增单个学生
    @PostMapping("/student")
    public ResponseEntity<String> addStudent(@RequestBody Student student) {
        try {
            if (studentService.findByStudentId(student.getStudentId()) != null) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("学生已存在");
            }
            studentService.saveStudent(student);
            return ResponseEntity.status(HttpStatus.CREATED).body("学生添加成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("添加学生失败");
        }
    }

    // 删除单个学生
    @DeleteMapping("/student/{studentId}")
    public ResponseEntity<String> deleteStudent(@PathVariable String studentId) {
        Student student = studentService.findByStudentId(studentId);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("学生不存在");
        }
        studentService.deleteStudentById(studentId);
        return ResponseEntity.ok("学生删除成功");
    }
}

