package com.skillchecker.repository;

import com.skillchecker.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByTaskIdOrderBySubmittedAtDesc(Long taskId);
}
