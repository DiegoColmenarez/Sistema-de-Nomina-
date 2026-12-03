package com.nomina.application.usecase;

import com.nomina.application.dto.EmployeeSummary;
import com.nomina.application.dto.EmployeeType;
import com.nomina.application.dto.HourlyContract;
import com.nomina.application.dto.SalariedContract;
import com.nomina.domain.vo.Money;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListEmployeesServiceTest {

    @Test
    void devuelveIdNombreYTipoDeCadaEmpleado() {
        SalariedContract ana = new SalariedContract(UUID.randomUUID(), "Ana",
                LocalDate.of(2020, 1, 1), new Money("1750905"));
        HourlyContract luis = new HourlyContract(UUID.randomUUID(), "Luis",
                LocalDate.of(2024, 1, 1), new Money("8338"), true);
        ListEmployeesUseCase useCase = new ListEmployeesService(new InMemoryEmployeeData(ana, luis));

        List<EmployeeSummary> result = useCase.execute();

        assertEquals(List.of(
                new EmployeeSummary(ana.employeeId(), "Ana", EmployeeType.SALARIED),
                new EmployeeSummary(luis.employeeId(), "Luis", EmployeeType.HOURLY)), result);
    }

    @Test
    void siNoHayEmpleadosDevuelveListaVacia() {
        ListEmployeesUseCase useCase = new ListEmployeesService(new InMemoryEmployeeData());

        assertTrue(useCase.execute().isEmpty());
    }
}