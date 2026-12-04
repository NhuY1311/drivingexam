package com.example.driving_exam_a1.dto;

public record SaveAnswerRequest(
        int questionOrder,
        Integer selectedOptionOrder
) {}
