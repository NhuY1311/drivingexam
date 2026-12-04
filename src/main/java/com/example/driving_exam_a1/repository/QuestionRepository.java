package com.example.driving_exam_a1.repository;

import com.example.driving_exam_a1.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByCategoryCodeOrderByQuestionNumberAsc(String categoryCode);
    List<Question> findByMotoEligibleTrueOrderByQuestionNumberAsc();
    List<Question> findAllByOrderByQuestionNumberAsc();
    Optional<Question> findByQuestionNumber(Integer questionNumber);
}
