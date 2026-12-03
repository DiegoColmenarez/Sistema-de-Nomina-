package com.nomina.infrastructure.adapter.hr;

import java.util.UUID;

public final class HrIntegrationException extends RuntimeException {

    private HrIntegrationException(String message) {
        super(message);
    }

    private HrIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }

    public static HrIntegrationException missingContractType(UUID employeeId) {
        return new HrIntegrationException(
                "El empleado " + employeeId + " recibido desde RR. HH. no tiene un tipo de contrato definido."
        );
    }

    public static HrIntegrationException unsupportedContractType(String contractType) {
        return new HrIntegrationException(
                "Tipo de contrato no soportado desde RR. HH.: " + contractType
        );
    }

    public static HrIntegrationException requestFailed(UUID employeeId, Throwable cause) {
        return new HrIntegrationException(
                "Error al consultar el servicio de RR. HH. para el empleado " + employeeId,
                cause
        );
    }

    public static HrIntegrationException fetchAllFailed(Throwable cause) {
        return new HrIntegrationException(
                "Error al consultar la lista de empleados desde el servicio de RR. HH.",
                cause
        );
    }
}