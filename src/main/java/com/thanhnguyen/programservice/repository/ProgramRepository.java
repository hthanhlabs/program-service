package com.thanhnguyen.programservice.repository;

import com.thanhnguyen.programservice.domain.entity.Program;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProgramRepository extends JpaRepository<Program, UUID> {

    boolean existsByCode(String code);

    Optional<Program> findByCode(String code);

    Page<Program> findByAdmissionYear(Integer admissionYear, Pageable pageable);
}
