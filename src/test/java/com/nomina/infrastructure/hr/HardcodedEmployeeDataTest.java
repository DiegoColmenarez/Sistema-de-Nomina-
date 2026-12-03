package com.nomina.infrastructure.hr;

import com.nomina.application.dto.CommissionContract;
import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.dto.EmployeeType;
import com.nomina.application.dto.HourlyContract;
import com.nomina.application.dto.SalariedContract;
import com.nomina.application.dto.TemporaryContract;
import com.nomina.domain.vo.Money;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class HardcodedEmployeeDataTest {

    private final HardcodedEmployeeData data = new HardcodedEmployeeData();

    private long countOf(EmployeeType type) {
        return data.findAll().stream().filter(c -> c.type() == type).count();
    }

    @Test
    void entregaQuinceEmpleados() {
        assertEquals(15, data.findAll().size());
    }

    @Test
    void losTiposQuedanRepartidosEnCuatroCuatroCuatroYTres() {
        assertEquals(4L, countOf(EmployeeType.SALARIED));
        assertEquals(4L, countOf(EmployeeType.HOURLY));
        assertEquals(4L, countOf(EmployeeType.COMMISSION));
        assertEquals(3L, countOf(EmployeeType.TEMPORARY));
    }

    @Test
    void losIdsSonUnicosYEstables() {
        List<EmployeeContract> first = data.findAll();
        List<EmployeeContract> second = new HardcodedEmployeeData().findAll();

        assertEquals(15, new HashSet<>(first.stream().map(EmployeeContract::employeeId).toList()).size());
        assertEquals(first, second);
    }

    @Test
    void todosCompartenElMismoSalarioBaseYLaMismaTarifaPorHora() {
        Money salary = new Money("1750905");
        Money hourlyRate = new Money("8338");

        for (EmployeeContract contract : data.findAll()) {
            switch (contract) {
                case SalariedContract c -> assertEquals(salary, c.monthlySalary());
                case CommissionContract c -> assertEquals(salary, c.baseSalary());
                case TemporaryContract c -> assertEquals(salary, c.monthlySalary());
                case HourlyContract c -> assertEquals(hourlyRate, c.hourlyRate());
            }
        }
    }

    @Test
    void findByIdEncuentraCadaEmpleadoDeLaLista() {
        for (EmployeeContract contract : data.findAll()) {
            assertEquals(contract, data.findById(contract.employeeId()).orElseThrow());
        }
    }

    @Test
    void findByIdDevuelveVacioSiElEmpleadoNoExiste() {
        assertFalse(data.findById(UUID.randomUUID()).isPresent());
    }
}