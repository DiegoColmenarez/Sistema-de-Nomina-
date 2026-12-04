package com.nomina.infrastructure.entrypoint.rest.dto.response;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

public record PayrollResponse(
        UUID id,
        UUID employeeId,
        String employeeName,
        YearMonth period,
        BigDecimal gross,
        BigDecimal bonuses,
        BigDecimal benefits,
        BigDecimal deductions,
        BigDecimal net) {
}