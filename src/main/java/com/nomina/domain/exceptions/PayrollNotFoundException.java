package com.nomina.domain.exceptions;

import java.time.YearMonth;
import java.util.UUID;

public class PayrollNotFoundException extends DomainException {

    private PayrollNotFoundException(String message) {
        super(message);
    }

    public static PayrollNotFoundException forEmployeeAndPeriod(UUID employeeId, YearMonth period) {
        return new PayrollNotFoundException(
                "No existe una nómina del empleado " + employeeId + " para el período " + period
        );
    }
}