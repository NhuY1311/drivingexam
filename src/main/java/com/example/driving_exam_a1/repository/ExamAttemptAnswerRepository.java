package com.example.driving_exam_a1.repository;

import com.example.driving_exam_a1.entity.ExamAttemptAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamAttemptAnswerRepository extends JpaRepository<ExamAttemptAnswer, Long> {
    List<ExamAttemptAnswer> findByAttemptIdOrderByQuestionOrderAsc(Long attemptId);
    Optional<ExamAttemptAnswer> findByAttemptIdAndQuestionOrder(Long attemptId, int questionOrder);
}
