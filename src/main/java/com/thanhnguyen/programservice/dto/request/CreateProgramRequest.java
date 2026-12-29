package com.thanhnguyen.programservice.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProgramRequest(
        @NotBlank(message = "Ma nganh la bat buoc")
        @Size(max = 20, message = "Ma nganh toi da 20 ky tu")
        String code,

        @NotBlank(message = "Ten nganh la bat buoc")
        @Size(max = 200, message = "Ten nganh toi da 200 ky tu")
        String name,

        @NotNull(message = "Nam tuyen sinh la bat buoc")
        @Min(value = 2020, message = "Nam tuyen sinh khong hop le")
        Integer admissionYear,

        @NotNull(message = "Chi tieu la bat buoc")
        @Min(value = 1, message = "Chi tieu phai lon hon 0")
        Integer quota,

        @DecimalMin(value = "0.0", message = "Diem chuan khong hop le")
        BigDecimal benchmarkScore
) {
}
