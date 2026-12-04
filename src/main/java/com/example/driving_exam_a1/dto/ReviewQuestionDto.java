package com.example.driving_exam_a1.dto;

import java.util.List;

public record ReviewQuestionDto(
        int questionOrder,
        Long questionId,
        Integer questionNumber,
        String topic,
        String content,
        String imageUrl,
        boolean critical,
        Integer selectedOptionOrder,
        int correctOptionOrder,
        boolean isCorrect,
        String explanation,
        List<ExamOptionDto> options
) {}
