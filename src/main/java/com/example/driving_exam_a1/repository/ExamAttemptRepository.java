package com.example.driving_exam_a1.repository;

import com.example.driving_exam_a1.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    List<ExamAttempt> findByUserSbdOrderByStartedAtDesc(String sbd);
    List<ExamAttempt> findTop30ByOrderByStartedAtDesc();
}
