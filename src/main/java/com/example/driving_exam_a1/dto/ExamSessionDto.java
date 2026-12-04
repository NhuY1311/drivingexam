package com.example.driving_exam_a1.dto;

import java.time.Instant;
import java.util.List;

public record ExamSessionDto(
        Long attemptId,
        String status,
        String sbd,
        String fullName,
        String idNumber,
        String categoryCode,
        String categoryName,
        String examTitle,
        int totalQuestions,
        int durationSeconds,
        long remainingSeconds,
        int passScore,
        Instant startedAt,
        List<ExamQuestionDto> questions
) {}
