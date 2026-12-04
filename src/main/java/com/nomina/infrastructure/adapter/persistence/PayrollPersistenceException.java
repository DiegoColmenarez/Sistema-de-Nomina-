package com.nomina.infrastructure.adapter.persistence;

public class PayrollPersistenceException extends RuntimeException {
    public PayrollPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}