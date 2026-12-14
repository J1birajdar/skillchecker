package com.skillchecker.repository;

import com.skillchecker.entity.Assessment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    @EntityGraph(attributePaths = {"employee", "tasks", "tasks.problem"})
    List<Assessment> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);

    @EntityGraph(attributePaths = {"employee", "tasks", "tasks.problem", "tasks.problem.testCases"})
    Optional<Assessment> findWithDetailsByIdAndRecruiterId(Long id, Long recruiterId);

    @EntityGraph(attributePaths = {"employee", "tasks", "tasks.problem", "tasks.problem.testCases"})
    Optional<Assessment> findWithDetailsByAccessCode(String accessCode);

    Optional<Assessment> findFirstByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
}
