package com.thanhnguyen.programservice.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateProgramRequest(
        @NotBlank(message = "Ten nganh la bat buoc")
        @Size(max = 200, message = "Ten nganh toi da 200 ky tu")
        String name,

        @NotNull(message = "Chi tieu la bat buoc")
        @Min(value = 1, message = "Chi tieu phai lon hon 0")
        Integer quota,

        @DecimalMin(value = "0.0", message = "Diem chuan khong hop le")
        BigDecimal benchmarkScore
) {
}
