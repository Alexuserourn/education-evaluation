package com.example.educationevaluation.controller;

import com.example.educationevaluation.utils.StudentDataImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/students")
public class StudentDataImportController {

    @Autowired
    private StudentDataImportService studentDataImportService;

    // 接收上传的文件并处理
    @PostMapping("/import")
    public ResponseEntity<String> importStudentData(@RequestParam("file") MultipartFile file) {
        // 检查文件类型
        if (!isValidXlsFile(file)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("请上传有效的 XLS 文件");
        }

        // 保存文件到临时位置
        String tempFilePath = saveFileToTempLocation(file);
        if (tempFilePath == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("文件保存失败");
        }

        try {
            // 调用服务处理数据导入
            String result = studentDataImportService.importStudentDataFromXLS(tempFilePath);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("数据导入失败");
        }
    }

    // 检查文件是否为有效的 XLS 文件
    private boolean isValidXlsFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    // 将文件保存到本地临时位置
    private String saveFileToTempLocation(MultipartFile file) {
        try {
            // 创建一个临时文件
            File tempFile = File.createTempFile("student_data_", ".xlsx");
            file.transferTo(tempFile); // 将上传的文件内容写入到临时文件
            return tempFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
