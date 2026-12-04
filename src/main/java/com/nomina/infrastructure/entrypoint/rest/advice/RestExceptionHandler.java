package com.nomina.infrastructure.entrypoint.rest.advice;

import com.nomina.domain.exceptions.DomainException;
import com.nomina.domain.exceptions.EmployeeNotFoundException;
import com.nomina.domain.exceptions.PayrollAlreadyGeneratedException;
import com.nomina.domain.exceptions.PayrollNotFoundException;
import com.nomina.infrastructure.adapter.hr.HrIntegrationException;
import com.nomina.infrastructure.adapter.persistence.PayrollPersistenceException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class RestExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler({EmployeeNotFoundException.class, PayrollNotFoundException.class})
    ProblemDetail handleNotFound(RuntimeException e) {
        return problem(HttpStatus.NOT_FOUND, "Recurso no encontrado", e.getMessage());
    }

    @ExceptionHandler(PayrollAlreadyGeneratedException.class)
    ProblemDetail handleConflict(PayrollAlreadyGeneratedException e) {
        return problem(HttpStatus.CONFLICT, "Nómina ya generada", e.getMessage());
    }

    @ExceptionHandler(DomainException.class)
    ProblemDetail handleBusinessRule(DomainException e) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio incumplida", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleBeanValidation(MethodArgumentNotValidException e) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return problem(HttpStatus.BAD_REQUEST, "Datos inválidos", detail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadable(HttpMessageNotReadableException e) {
        return problem(HttpStatus.BAD_REQUEST, "Cuerpo ilegible",
                "El cuerpo de la petición no es un JSON válido o tiene valores con formato incorrecto.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return problem(HttpStatus.BAD_REQUEST, "Parámetro inválido",
                "El valor '" + e.getValue() + "' no es válido para '" + e.getName() + "'.");
    }

    @ExceptionHandler(HrIntegrationException.class)
    ProblemDetail handleHrFailure(HrIntegrationException e) {
        log.error("Fallo en la integración con RR. HH.", e);
        return problem(HttpStatus.BAD_GATEWAY, "RR. HH. no disponible",
                "No se pudo obtener la información del empleado desde RR. HH.");
    }

    @ExceptionHandler(PayrollPersistenceException.class)
    ProblemDetail handlePersistence(PayrollPersistenceException e) {
        log.error("Fallo de persistencia", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
                "No se pudo completar la operación. Intenta de nuevo más tarde.");
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}