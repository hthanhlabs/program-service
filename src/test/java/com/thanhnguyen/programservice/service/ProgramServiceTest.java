package com.thanhnguyen.programservice.service;

import com.thanhnguyen.programservice.domain.entity.Program;
import com.thanhnguyen.programservice.domain.entity.ProgramStatus;
import com.thanhnguyen.programservice.dto.request.CreateProgramRequest;
import com.thanhnguyen.programservice.dto.request.UpdateProgramRequest;
import com.thanhnguyen.programservice.exception.ProgramExceptions.DuplicateProgramCodeException;
import com.thanhnguyen.programservice.exception.ProgramExceptions.ProgramNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class ProgramServiceTest {

    @Autowired
    private ProgramService programService;

    @Test
    void createProgramSucceeds() {
        Program created = programService.create(sampleRequest("CS101"));

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(ProgramStatus.ACTIVE);
    }

    @Test
    void createProgramWithDuplicateCodeThrows() {
        programService.create(sampleRequest("CS102"));

        assertThatThrownBy(() -> programService.create(sampleRequest("CS102")))
                .isInstanceOf(DuplicateProgramCodeException.class);
    }

    @Test
    void getByIdThrowsWhenNotFound() {
        assertThatThrownBy(() -> programService.getById(UUID.randomUUID()))
                .isInstanceOf(ProgramNotFoundException.class);
    }

    @Test
    void updateProgramChangesNameQuotaAndScore() {
        Program created = programService.create(sampleRequest("CS103"));

        Program updated = programService.update(created.getId(),
                new UpdateProgramRequest("Cong nghe thong tin moi", 200, new BigDecimal("26.50")));

        assertThat(updated.getName()).isEqualTo("Cong nghe thong tin moi");
        assertThat(updated.getQuota()).isEqualTo(200);
        assertThat(updated.getBenchmarkScore()).isEqualByComparingTo("26.50");
        // code va admissionYear khong doi
        assertThat(updated.getCode()).isEqualTo("CS103");
    }

    @Test
    void closeProgramSetsStatusClosed() {
        Program created = programService.create(sampleRequest("CS104"));

        Program closed = programService.close(created.getId());

        assertThat(closed.getStatus()).isEqualTo(ProgramStatus.CLOSED);
    }

    private CreateProgramRequest sampleRequest(String code) {
        return new CreateProgramRequest(code, "Cong nghe thong tin", 2027, 150, new BigDecimal("24.00"));
    }
}
