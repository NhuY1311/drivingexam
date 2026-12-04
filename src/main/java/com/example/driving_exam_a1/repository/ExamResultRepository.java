package com.example.driving_exam_a1.repository;

import com.example.driving_exam_a1.entity.ExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {
    Optional<ExamResult> findByAttemptId(Long attemptId);
}
