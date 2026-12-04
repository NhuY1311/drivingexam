package com.example.driving_exam_a1.dto;

import java.time.Instant;

public record ExamHistoryItemDto(
        Long attemptId,
        String sbd,
        String fullName,
        String categoryCode,
        String examTitle,
        String status,
        Instant startedAt,
        Instant submittedAt,
        Integer correctCount,
        Integer totalQuestions,
        Integer criticalWrongCount,
        Boolean passed,
        Integer timeSpentSeconds
) {}
