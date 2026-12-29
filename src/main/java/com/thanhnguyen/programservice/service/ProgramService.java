package com.thanhnguyen.programservice.service;

import com.thanhnguyen.programservice.domain.entity.Program;
import com.thanhnguyen.programservice.domain.entity.ProgramStatus;
import com.thanhnguyen.programservice.dto.request.CreateProgramRequest;
import com.thanhnguyen.programservice.dto.request.UpdateProgramRequest;
import com.thanhnguyen.programservice.exception.ProgramExceptions.*;
import com.thanhnguyen.programservice.repository.ProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramService {

    private final ProgramRepository programRepository;

    @Transactional
    public Program create(CreateProgramRequest request) {
        if (programRepository.existsByCode(request.code())) {
            throw new DuplicateProgramCodeException("Ma nganh da ton tai: " + request.code());
        }

        Program program = Program.builder()
                .code(request.code())
                .name(request.name())
                .admissionYear(request.admissionYear())
                .quota(request.quota())
                .benchmarkScore(request.benchmarkScore())
                .status(ProgramStatus.ACTIVE)
                .build();

        Program saved = programRepository.save(program);
        log.info("Program created id={} code={}", saved.getId(), saved.getCode());
        return saved;
    }

    public Program getById(UUID id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new ProgramNotFoundException("Khong tim thay chuong trinh: " + id));
    }

    public Page<Program> list(Integer admissionYear, Pageable pageable) {
        if (admissionYear != null) {
            return programRepository.findByAdmissionYear(admissionYear, pageable);
        }
        return programRepository.findAll(pageable);
    }

    @Transactional
    public Program update(UUID id, UpdateProgramRequest request) {
        Program program = getById(id);
        program.setName(request.name());
        program.setQuota(request.quota());
        program.setBenchmarkScore(request.benchmarkScore());
        return programRepository.save(program);
    }

    @Transactional
    public Program close(UUID id) {
        Program program = getById(id);
        program.setStatus(ProgramStatus.CLOSED);
        return programRepository.save(program);
    }
}
