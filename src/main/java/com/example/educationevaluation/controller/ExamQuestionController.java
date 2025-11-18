package com.example.educationevaluation.controller;

import com.example.educationevaluation.entity.ExamQuestion;
import com.example.educationevaluation.service.ExamQuestionService;
import com.example.educationevaluation.utils.DifyService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/questions")
public class ExamQuestionController {

    @Autowired
    private ExamQuestionService examQuestionService;

    // 获取所有题目
    @GetMapping
    public List<ExamQuestion> getAllQuestions() {
        return examQuestionService.getAllQuestions();
    }

    // 根据ID删除题目
    @DeleteMapping("/{id}")
    public void deleteQuestion(@PathVariable Integer id) {
        examQuestionService.deleteQuestion(id);
    }

    // 添加新题目
    @PostMapping
    public ExamQuestion addQuestion(@RequestBody ExamQuestion question) {
        return examQuestionService.saveQuestion(question);
    }

    // 更新题目
    @PutMapping("/{id}")
    public ExamQuestion updateQuestion(@PathVariable Integer id, @RequestBody ExamQuestion question) {
        return examQuestionService.updateQuestion(id, question);
    }

    // 接受文件并处理
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        // 保存文件到本地临时目录
        String tempFilePath = saveFileToTempLocation(file);

        if (tempFilePath != null) {
            try {
                // 调用 DifyService 处理文件并获取 JSON 数据
                JSONArray questionsData = DifyService.processFile(tempFilePath);
                // 解析 JSON 数据并保存到数据库
                if (questionsData != null) {
                    for (int i = 0; i < questionsData.length(); i++) {
                        JSONObject questionJson = questionsData.getJSONObject(i);

                        // 创建 ExamQuestion 实体对象并设置值
                        ExamQuestion question = new ExamQuestion();
                        question.setContent(questionJson.getString("题目内容"));
                        question.setType(ExamQuestion.QuestionType.valueOf(questionJson.getString("题目类型")));
                        question.setCorrectAnswer(questionJson.getString("正确答案"));
                        question.setScore(questionJson.getInt("分值"));

                        // 保存题目到数据库
                        examQuestionService.saveQuestion(question);
                    }
                }

                return ResponseEntity.ok("文件处理并保存成功");
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("文件处理失败: " + e.getMessage());
            }
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("文件保存失败");
    }

    // 将文件保存到临时目录
    private String saveFileToTempLocation(MultipartFile file) {
        try {
            // 临时文件路径
            String tempFilePath = System.getProperty("java.io.tmpdir") + File.separator + file.getOriginalFilename();
            // 保存文件
            File tempFile = new File(tempFilePath);
            file.transferTo(tempFile);

            return tempFilePath;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
