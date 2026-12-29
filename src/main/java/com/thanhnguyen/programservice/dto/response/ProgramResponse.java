package com.thanhnguyen.programservice.dto.response;

import com.thanhnguyen.programservice.domain.entity.Program;
import com.thanhnguyen.programservice.domain.entity.ProgramStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProgramResponse(
        UUID id,
        String code,
        String name,
        Integer admissionYear,
        Integer quota,
        BigDecimal benchmarkScore,
        ProgramStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static ProgramResponse from(Program program) {
        return new ProgramResponse(
                program.getId(),
                program.getCode(),
                program.getName(),
                program.getAdmissionYear(),
                program.getQuota(),
                program.getBenchmarkScore(),
                program.getStatus(),
                program.getCreatedAt(),
                program.getUpdatedAt()
        );
    }
}
