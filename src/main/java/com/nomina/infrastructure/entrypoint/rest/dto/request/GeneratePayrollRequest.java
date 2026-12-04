package com.nomina.infrastructure.entrypoint.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.YearMonth;

public record GeneratePayrollRequest(
        @NotNull(message = "El período es obligatorio (formato yyyy-MM).")
        YearMonth period,
        Integer hoursWorked,
        BigDecimal sales) {
}
