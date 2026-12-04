package com.example.driving_exam_a1.controller;

import com.example.driving_exam_a1.dto.CandidateDto;
import com.example.driving_exam_a1.entity.ExamSet;
import com.example.driving_exam_a1.entity.LicenseCategory;
import com.example.driving_exam_a1.service.ExamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CandidateController {

    private final ExamService examService;

    public CandidateController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping("/categories")
    public List<LicenseCategory> getCategories() {
        return examService.getAllCategories();
    }

    @GetMapping("/exam-sets")
    public List<ExamSet> getExamSets(@RequestParam(defaultValue = "A1") String category) {
        return examService.getExamSets(category);
    }

    @GetMapping("/candidates/{sbd}")
    public CandidateDto getCandidate(@PathVariable String sbd) {
        return examService.getCandidateBySbd(sbd);
    }

    @PostMapping("/candidates")
    public CandidateDto saveCandidate(@RequestBody CandidateDto req) {
        return examService.upsertCandidate(req);
    }
}
