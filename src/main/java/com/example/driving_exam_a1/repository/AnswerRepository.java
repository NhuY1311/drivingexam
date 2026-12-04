package com.example.driving_exam_a1.repository;

import com.example.driving_exam_a1.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByQuestionIdOrderByOptionOrderAsc(Long questionId);
}
