package com.nomina.domain.exceptions;

import java.time.YearMonth;
import java.util.UUID;

public class PayrollNotFoundException extends RuntimeException {
    public PayrollNotFoundException(UUID employeeId, YearMonth period) {
        super("No existe una nómina del empleado " + employeeId + " para el período " + period);
    }
}