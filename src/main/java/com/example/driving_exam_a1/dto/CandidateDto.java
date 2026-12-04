package com.example.driving_exam_a1.dto;

public record CandidateDto(
        String sbd,
        String fullName,
        String birthDate,
        String idNumber,
        String address,
        String trainingUnit,
        String defaultCategoryCode
) {}
