package com.nomina.domain.exceptions;

import java.util.UUID;

public class EmployeeNotFoundException extends DomainException {

    private EmployeeNotFoundException(String message) {
        super(message);
    }

    public static EmployeeNotFoundException withId(UUID employeeId) {
        return new EmployeeNotFoundException("No existe un empleado con id " + employeeId);
    }
}