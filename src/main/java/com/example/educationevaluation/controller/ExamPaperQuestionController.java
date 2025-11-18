package com.example.educationevaluation.controller;
import com.example.educationevaluation.entity.ExamAnswer;
import com.example.educationevaluation.entity.ExamPaperQuestion;
import com.example.educationevaluation.entity.ExamQuestion;
import com.example.educationevaluation.service.ExamPaperQuestionService;
import com.example.educationevaluation.service.ExamQuestionService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.educationevaluation.service.ExamAnswerService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
@RestController
@RequestMapping("/api/exam-paper-questions")
@RequiredArgsConstructor
public class ExamPaperQuestionController {

    private final ExamPaperQuestionService examPaperQuestionService;
    private final ExamQuestionService examQuestionService;

    @GetMapping("/{id}/number")
    public ResponseEntity<String> getExamQuestionNumber(@PathVariable Integer id) {
        // 通过 exam_paper_question 的 id 查找 exam_paper_question
        ExamPaperQuestion examPaperQuestion = examPaperQuestionService.findById(id);

        // 如果 exam_paper_question 不存在，返回 404
        if (examPaperQuestion == null) {
            return ResponseEntity.notFound().build();
        }

        // 返回 exam_paper_question 的 questionNumber
        return ResponseEntity.ok(examPaperQuestion.getQuestionNumber());
    }

    // 根据 exam_paper_question 的 id 查询对应的 ExamQuestion 题目分值
    @GetMapping("/{id}/score")
    public ResponseEntity<Integer> getExamQuestionScore(@PathVariable Integer id) {
        // 通过 exam_paper_question 的 id 查找 exam_paper_question
        ExamPaperQuestion examPaperQuestion = examPaperQuestionService.findById(id);

        // 如果 exam_paper_question 不存在，返回 404
        if (examPaperQuestion == null) {
            return ResponseEntity.notFound().build();
        }

        // 获取对应的 ExamQuestion
        ExamQuestion examQuestion = examQuestionService.findById(examPaperQuestion.getQuestionId());

        // 如果 ExamQuestion 不存在，返回 404
        if (examQuestion == null) {
            return ResponseEntity.notFound().build();
        }

        // 返回 ExamQuestion 的分值
        return ResponseEntity.ok(examQuestion.getScore());
    }
    @Autowired
    private ExamAnswerService examAnswerService;
    // 新增的接口：查询该学生是否已提交该试题答案
    @GetMapping("/check-answer-submission")
    public ResponseEntity<Boolean> checkAnswerSubmission(
            @RequestParam("studentId") String studentId,
            @RequestParam("examPaperQuestionId") Integer examPaperQuestionId) {

        boolean exists = examAnswerService.existsByStudentIdAndExamPaperQuestionId(studentId, examPaperQuestionId);
        return ResponseEntity.ok(exists);
    }
    @Data
    public static class ExamAnswerDTO {
        private String studentId;
        private Integer examPaperQuestionId;
        private String studentAnswer;
    }
    @PostMapping("/submit")
    public ResponseEntity<?> submitExamAnswers(@RequestBody List<ExamAnswerDTO> answers) {
        List<ExamAnswer> savedAnswers = new ArrayList<>();

        for (ExamAnswerDTO dto : answers) {
            ExamPaperQuestion question = examPaperQuestionService.findById(dto.getExamPaperQuestionId());
            ExamQuestion examQuestion = examQuestionService.findById(question.getQuestionId());

            Integer score = null; // 默认主观题不评分

            if (examQuestion != null) {
                String correctAnswer = examQuestion.getCorrectAnswer();
                String studentAnswer = dto.getStudentAnswer().trim();

                // 打印调试信息：显示当前处理的题目信息
                System.out.println("Processing questionId: " + dto.getExamPaperQuestionId());
                System.out.println("Correct answer: " + correctAnswer);
                System.out.println("Student answer: " + studentAnswer);

                if (correctAnswer != null) {
                    switch (examQuestion.getType()) {
                        case SINGLE_CHOICE:
                        case TRUE_FALSE:
                            // 直接比较
                            score = correctAnswer.equalsIgnoreCase(studentAnswer) ? examQuestion.getScore() : 0;
                            break;

                        case MULTIPLE_CHOICE:
                            // 按逗号分割后排序，再比较
                            List<String> correctList = Arrays.asList(correctAnswer.split(","));
                            List<String> studentList = Arrays.asList(studentAnswer.split(","));
                            Collections.sort(correctList);
                            Collections.sort(studentList);
                            score = correctList.equals(studentList) ? examQuestion.getScore() : 0;
                            break;

                        case FILL_IN_THE_BLANK:
                            // 直接比较填空答案（可扩展模糊匹配）
                            score = correctAnswer.equalsIgnoreCase(studentAnswer) ? examQuestion.getScore() : 0;
                            break;
                    }
                }

                // 打印调试信息：显示计算的分数
                System.out.println("Calculated score for question " + dto.getExamPaperQuestionId() + ": " + score);

                // 保存答案
                ExamAnswer answer = new ExamAnswer();
                answer.setStudentId(dto.getStudentId());
                answer.setExamPaperQuestionId(dto.getExamPaperQuestionId());
                answer.setStudentAnswer(dto.getStudentAnswer());
                answer.setScore(score);

                savedAnswers.add(examAnswerService.save(answer));
            } else {
                System.out.println("Exam question not found for questionId: " + dto.getExamPaperQuestionId());
            }
        }

        return ResponseEntity.ok(savedAnswers);
    }

    /**
     * 根据考试ID查询所有试卷题目及对应题目内容
     * @param examId 考试ID
     * @return 返回所有试卷题目信息
     */
    @GetMapping("/get-exam-paper-questions")
    public ResponseEntity<List<ExamPaperQuestionWithDetailsDTO>> getExamPaperQuestionsWithDetails(
            @RequestParam("examId") Integer examId) {

        // 查询所有试卷题目
        List<ExamPaperQuestion> examPaperQuestions = examPaperQuestionService.findByExamId(examId);
        if (examPaperQuestions.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null); // 试卷题目不存在
        }

        // 查询相关的题目内容
        List<ExamPaperQuestionWithDetailsDTO> responseList = new ArrayList<>();
        for (ExamPaperQuestion examPaperQuestion : examPaperQuestions) {
            ExamQuestion examQuestion = examQuestionService.findById(examPaperQuestion.getQuestionId());
            if (examQuestion != null) {
                // 合并数据并填充到 DTO 中
                ExamPaperQuestionWithDetailsDTO response = new ExamPaperQuestionWithDetailsDTO(
                        examPaperQuestion.getId(), // examPaperQuestionId
                        examPaperQuestion.getExamId(),
                        examPaperQuestion.getQuestionId(),
                        examPaperQuestion.getQuestionNumber(),
                        examQuestion.getContent(),
                        examQuestion.getType(),
                        examQuestion.getCorrectAnswer(),
                        examQuestion.getScore()
                );
                responseList.add(response);
            }
        }

        return ResponseEntity.ok(responseList);
    }

    @Data
    @AllArgsConstructor
    public static class ExamPaperQuestionWithDetailsDTO {
        private Integer examPaperQuestionId; // 试卷题目 ID
        private Integer examId;
        private Integer questionId;
        private String questionNumber;
        private String content; // 题目内容
        private ExamQuestion.QuestionType type; // 题目类型
        private String correctAnswer; // 正确答案
        private Integer score; // 题目分值
    }


    /**
     * 根据考试ID查询是否存在试卷
     * @param examId 考试ID
     * @return 返回是否存在试卷的状态
     */
    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkIfExamHasPaper(@RequestParam("examId") Integer examId) {
        boolean exists = examPaperQuestionService.existsByExamId(examId);
        return ResponseEntity.ok(exists);
    }

    /**
     * 发布试卷题目
     * @param examPaperQuestions 传递的试卷题目列表
     * @return 返回发布试卷成功或失败的消息
     */
    @PostMapping("/publish")
    public ResponseEntity<String> publishExamPaper(@RequestBody List<ExamPaperQuestionDTO> examPaperQuestions) {
        try {
            examPaperQuestionService.saveExamPaperQuestions(examPaperQuestions);
            return ResponseEntity.ok("试卷发布成功！");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("发布试卷失败，请稍后再试");
        }
    }
    @Data
    public static class ExamPaperQuestionDTO {
        private Integer examId;
        private Integer questionId;
        private String sequence; // 题目序列（可以是类似"3.2.4"的格式）
    }

}
