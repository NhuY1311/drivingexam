package com.example.driving_exam_a1.dto;

public record StartExamRequest(
        String sbd,
        String fullName,
        String birthDate,
        String idNumber,
        String address,
        String trainingUnit,
        String categoryCode,
        String examSetCode
) {}
