package com.example.driving_exam_a1.dto;

import java.util.List;

public record ExamQuestionDto(
        int questionOrder,
        Long questionId,
        Integer questionNumber,
        String topic,
        String content,
        String imageUrl,
        boolean critical,
        Integer selectedOptionOrder,
        List<ExamOptionDto> options
) {}
