package com.example.educationevaluation.controller;

import com.example.educationevaluation.entity.GradingPageDTO;
import com.example.educationevaluation.service.ExamAnswerService;
import com.example.educationevaluation.service.GradingPageService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/grade")
@RestController
public class GradingPageController {

    @Autowired
    private GradingPageService gradingPageService;

    @Autowired
    private ExamAnswerService examAnswerService;


    @GetMapping("/gradingPage")
    public List<GradingPageDTO> getGradingPage(@RequestParam Integer examId) {
        return gradingPageService.getGradingPageByExamId(examId);
    }
    // 接收评分并更新
    @PutMapping("/submitScore")
    public ResponseEntity<String> submitScore(@RequestBody GradingScoreRequest gradingScoreRequest) {
        // 调用 service 层的 submitScore 方法来更新评分
        examAnswerService.submitScore(gradingScoreRequest.getAnswerId(), gradingScoreRequest.getScore());
        return ResponseEntity.ok("Score submitted successfully");
    }
    @Getter
    public static class GradingScoreRequest {
        // Getters and setters
        private Integer answerId;
        private Integer score;

        public void setAnswerId(Integer answerId) {
            this.answerId = answerId;
        }

        public void setScore(Integer score) {
            this.score = score;
        }
    }

}




