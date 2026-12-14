package com.skillchecker.repository;

import com.skillchecker.entity.AssessmentTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssessmentTaskRepository extends JpaRepository<AssessmentTask, Long> {
    Optional<AssessmentTask> findByIdAndAssessmentId(Long id, Long assessmentId);

    @Query("SELECT t.problem.id, COUNT(t) FROM AssessmentTask t WHERE t.assessment.recruiter.id = :recruiterId GROUP BY t.problem.id")
    List<Object[]> countAssignmentsByProblemForRecruiter(@Param("recruiterId") Long recruiterId);

    @Query("SELECT t.language, t.problem.id FROM AssessmentTask t WHERE t.assessment.recruiter.id = :recruiterId ORDER BY t.id DESC")
    List<Object[]> findRecentProblemIdsByLanguageForRecruiter(@Param("recruiterId") Long recruiterId);
}
