package com.skillchecker.repository;

import com.skillchecker.entity.CodingProblem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CodingProblemRepository extends JpaRepository<CodingProblem, Long> {

    @EntityGraph(attributePaths = {"testCases"})
    @Query("SELECT p FROM CodingProblem p WHERE p.systemDefault = true OR p.recruiter.id = :recruiterId ORDER BY p.language ASC, p.id ASC")
    List<CodingProblem> findAvailableForRecruiter(@Param("recruiterId") Long recruiterId);

    @EntityGraph(attributePaths = {"testCases"})
    @Query("SELECT p FROM CodingProblem p WHERE LOWER(p.language) = LOWER(:language) AND (p.systemDefault = true OR p.recruiter.id = :recruiterId) ORDER BY p.recruiter.id DESC, p.id ASC")
    List<CodingProblem> findByLanguageForRecruiter(@Param("language") String language, @Param("recruiterId") Long recruiterId);

    @EntityGraph(attributePaths = {"testCases"})
    Optional<CodingProblem> findWithTestCasesById(Long id);
}
