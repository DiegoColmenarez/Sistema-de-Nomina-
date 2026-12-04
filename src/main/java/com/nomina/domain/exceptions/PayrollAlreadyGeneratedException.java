package com.nomina.domain.exceptions;

import java.time.YearMonth;
import java.util.UUID;

public class PayrollAlreadyGeneratedException extends DomainException {

    private PayrollAlreadyGeneratedException(String message) {
        super(message);
    }

    public static PayrollAlreadyGeneratedException forEmployeeAndPeriod(UUID employeeId, YearMonth period) {
        return new PayrollAlreadyGeneratedException(
                "Ya existe una nómina del empleado " + employeeId + " para el período " + period
        );
    }
}