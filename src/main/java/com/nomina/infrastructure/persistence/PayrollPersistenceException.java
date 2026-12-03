package com.nomina.infrastructure.persistence;

public class PayrollPersistenceException extends RuntimeException {
    public PayrollPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}