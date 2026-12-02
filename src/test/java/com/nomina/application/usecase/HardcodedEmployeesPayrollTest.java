package com.nomina.application.usecase;

import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.dto.command.GeneratePayrollCommand;
import com.nomina.application.factory.PayrollCalculatorFactory;
import com.nomina.infrastructure.hr.HardcodedEmployeeData;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Comprueba que los 15 empleados de ejemplo cumplen las reglas del dominio. */
class HardcodedEmployeesPayrollTest {

    @Test
    void losQuinceEmpleadosPuedenGenerarSuNominaDeNoviembre2026() {
        HardcodedEmployeeData employees = new HardcodedEmployeeData();
        InMemoryPayrollStore store = new InMemoryPayrollStore();
        GeneratePayrollService service =
                new GeneratePayrollService(employees, store, new PayrollCalculatorFactory());

        for (EmployeeContract contract : employees.findAll()) {
            service.execute(new GeneratePayrollCommand(contract.employeeId(),
                    YearMonth.of(2026, 11), 160, new BigDecimal("25000000")));
        }

        assertEquals(15, store.all().size());
    }
}