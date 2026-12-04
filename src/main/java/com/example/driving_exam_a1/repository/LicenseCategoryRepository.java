package com.example.driving_exam_a1.repository;

import com.example.driving_exam_a1.entity.LicenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LicenseCategoryRepository extends JpaRepository<LicenseCategory, Long> {
    Optional<LicenseCategory> findByCode(String code);
}
