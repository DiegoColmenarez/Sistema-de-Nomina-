package com.nomina.application.ports.out;

import com.nomina.application.dto.PayrollResult;

import java.time.YearMonth;
import java.util.UUID;

public interface SavePayrollPort {
    void save(PayrollResult result);
    boolean existsByEmployeeAndPeriod(UUID employeeId, YearMonth period);
}