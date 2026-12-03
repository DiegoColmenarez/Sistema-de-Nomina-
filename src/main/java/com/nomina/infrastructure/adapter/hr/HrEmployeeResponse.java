package com.nomina.infrastructure.adapter.hr;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record HrEmployeeResponse(
        UUID employeeId,
        String name,
        String contractType,
        LocalDate hireDate,
        BigDecimal monthlySalary,
        BigDecimal baseSalary,
        BigDecimal hourlyRate,
        boolean acceptsSavingsFund
) {}