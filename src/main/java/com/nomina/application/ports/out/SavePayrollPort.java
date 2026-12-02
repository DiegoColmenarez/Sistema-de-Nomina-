package com.nomina.application.ports.out;

import com.nomina.application.dto.PayrollResult;

import java.time.YearMonth;

public interface SavePayrollPort {
    void save(PayrollResult result);
    boolean existsByEmployeeAndPeriod(String employeeId, YearMonth period);
}