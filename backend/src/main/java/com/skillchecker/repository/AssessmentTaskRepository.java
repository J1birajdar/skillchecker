package com.skillchecker.repository;

import com.skillchecker.entity.AssessmentTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssessmentTaskRepository extends JpaRepository<AssessmentTask, Long> {
    Optional<AssessmentTask> findByIdAndAssessmentId(Long id, Long assessmentId);
}
