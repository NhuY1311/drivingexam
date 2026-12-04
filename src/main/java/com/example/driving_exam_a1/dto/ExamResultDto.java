package com.example.driving_exam_a1.dto;

import java.time.Instant;
import java.util.List;

public record ExamResultDto(
        Long attemptId,
        String sbd,
        String fullName,
        String birthDate,
        String idNumber,
        String address,
        String categoryCode,
        String examTitle,
        int correctCount,
        int wrongCount,
        int unansweredCount,
        int totalQuestions,
        int passScore,
        int criticalWrongCount,
        boolean passed,
        String failReason,
        int timeSpentSeconds,
        Instant startedAt,
        Instant submittedAt,
        List<ReviewQuestionDto> questions
) {}
