package com.nomina.application.dto.query;

import java.time.YearMonth;
import java.util.UUID;

public record GetPayrollQuery(UUID employeeId, YearMonth period) {}
