package com.thanhnguyen.programservice.controller;

import com.thanhnguyen.programservice.domain.entity.Program;
import com.thanhnguyen.programservice.dto.request.CreateProgramRequest;
import com.thanhnguyen.programservice.dto.request.UpdateProgramRequest;
import com.thanhnguyen.programservice.dto.response.ApiResponse;
import com.thanhnguyen.programservice.dto.response.ProgramResponse;
import com.thanhnguyen.programservice.service.ProgramService;
import com.thanhnguyen.programservice.web.RoleGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/programs")
@RequiredArgsConstructor
public class ProgramController {

    private final ProgramService programService;
    private final RoleGuard roleGuard;

    @PostMapping
    public ResponseEntity<ApiResponse<ProgramResponse>> create(
            @Valid @RequestBody CreateProgramRequest request,
            HttpServletRequest httpRequest
    ) {
        roleGuard.requireAdmin(httpRequest);
        Program created = programService.create(request);

        ApiResponse<ProgramResponse> body = ApiResponse.success(
                HttpStatus.CREATED.value(),
                "PROGRAM_CREATE_SUCCESS",
                "Program created successfully",
                ProgramResponse.from(created),
                httpRequest.getRequestURI(),
                httpRequest.getHeader("X-Correlation-Id")
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgramResponse>> getById(
            @PathVariable UUID id, HttpServletRequest httpRequest
    ) {
        Program program = programService.getById(id);

        ApiResponse<ProgramResponse> body = ApiResponse.success(
                HttpStatus.OK.value(),
                "PROGRAM_FETCH_SUCCESS",
                "Program fetched successfully",
                ProgramResponse.from(program),
                httpRequest.getRequestURI(),
                httpRequest.getHeader("X-Correlation-Id")
        );

        return ResponseEntity.ok(body);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProgramResponse>>> list(
            @RequestParam(required = false) Integer admissionYear,
            Pageable pageable,
            HttpServletRequest httpRequest
    ) {
        Page<ProgramResponse> page = programService.list(admissionYear, pageable)
                .map(ProgramResponse::from);

        ApiResponse<Page<ProgramResponse>> body = ApiResponse.success(
                HttpStatus.OK.value(),
                "PROGRAM_LIST_SUCCESS",
                "Programs fetched successfully",
                page,
                httpRequest.getRequestURI(),
                httpRequest.getHeader("X-Correlation-Id")
        );

        return ResponseEntity.ok(body);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgramResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProgramRequest request,
            HttpServletRequest httpRequest
    ) {
        roleGuard.requireAdmin(httpRequest);
        Program updated = programService.update(id, request);

        ApiResponse<ProgramResponse> body = ApiResponse.success(
                HttpStatus.OK.value(),
                "PROGRAM_UPDATE_SUCCESS",
                "Program updated successfully",
                ProgramResponse.from(updated),
                httpRequest.getRequestURI(),
                httpRequest.getHeader("X-Correlation-Id")
        );

        return ResponseEntity.ok(body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgramResponse>> close(
            @PathVariable UUID id, HttpServletRequest httpRequest
    ) {
        roleGuard.requireAdmin(httpRequest);
        Program closed = programService.close(id);

        ApiResponse<ProgramResponse> body = ApiResponse.success(
                HttpStatus.OK.value(),
                "PROGRAM_CLOSE_SUCCESS",
                "Program closed successfully",
                ProgramResponse.from(closed),
                httpRequest.getRequestURI(),
                httpRequest.getHeader("X-Correlation-Id")
        );

        return ResponseEntity.ok(body);
    }
}
