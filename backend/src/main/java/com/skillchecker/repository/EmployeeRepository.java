package com.skillchecker.repository;

import com.skillchecker.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);
    Optional<Employee> findByIdAndRecruiterId(Long id, Long recruiterId);
    boolean existsByRecruiterIdAndEmailIgnoreCase(Long recruiterId, String email);
    long countByRecruiterId(Long recruiterId);
}
