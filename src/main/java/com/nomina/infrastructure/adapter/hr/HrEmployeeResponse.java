package com.nomina.infrastructure.adapter.hr;

import java.math.BigDecimal;

public record HrEmployeeResponse(
        String id,
        String fullName,
        String contractType,
        BigDecimal baseSalary,
        BigDecimal hourlyRate,
        BigDecimal commissionRate,
        Integer seniorityYears
) {}