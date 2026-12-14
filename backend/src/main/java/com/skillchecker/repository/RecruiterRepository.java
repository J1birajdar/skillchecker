package com.skillchecker.repository;

import com.skillchecker.entity.Recruiter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecruiterRepository extends JpaRepository<Recruiter, Long> {
    Optional<Recruiter> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
