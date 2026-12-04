package com.example.driving_exam_a1.repository;

import com.example.driving_exam_a1.entity.ExamSet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExamSetRepository extends JpaRepository<ExamSet, Long> {
    List<ExamSet> findByCategoryCodeOrderByIdAsc(String categoryCode);
    Optional<ExamSet> findByCode(String code);
}
