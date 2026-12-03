package com.nomina.domain.exceptions;

import java.time.YearMonth;
import java.util.UUID;

public class PayrollAlreadyGeneratedException extends RuntimeException {
    public PayrollAlreadyGeneratedException(UUID employeeId, YearMonth period) {
        super("Ya existe una nómina del empleado " + employeeId + " para el período " + period);
    }
}