package com.example.driving_exam_a1.controller;

import com.example.driving_exam_a1.dto.*;
import com.example.driving_exam_a1.service.ExamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping("/start")
    public ExamSessionDto startExam(@RequestBody StartExamRequest req) {
        return examService.startExam(req);
    }

    @GetMapping("/{attemptId}")
    public ExamSessionDto getSession(@PathVariable Long attemptId) {
        return examService.getExamSession(attemptId);
    }

    @PutMapping("/{attemptId}/answer")
    public Map<String, Object> saveAnswer(@PathVariable Long attemptId, @RequestBody SaveAnswerRequest req) {
        examService.saveAnswer(attemptId, req);
        return Map.of("saved", true, "questionOrder", req.questionOrder());
    }

    @PostMapping("/{attemptId}/submit")
    public ExamResultDto submitExam(@PathVariable Long attemptId,
                                    @RequestParam(defaultValue = "false") boolean expired) {
        return examService.submitExam(attemptId, expired);
    }

    @GetMapping("/{attemptId}/result")
    public ExamResultDto getResult(@PathVariable Long attemptId) {
        return examService.getExamResult(attemptId);
    }

    @GetMapping("/history")
    public List<ExamHistoryItemDto> getHistory(@RequestParam(required = false) String sbd) {
        return examService.getHistory(sbd);
    }
}
