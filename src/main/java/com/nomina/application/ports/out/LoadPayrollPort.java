package com.nomina.application.ports.out;

import com.nomina.application.dto.PayrollResult;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadPayrollPort {
    Optional<PayrollResult> findByEmployeeAndPeriod(UUID employeeId, YearMonth period);

    /** Nóminas del empleado, de la más reciente a la más antigua. Lista vacía si no tiene. */
    List<PayrollResult> findByEmployee(UUID employeeId);
}
