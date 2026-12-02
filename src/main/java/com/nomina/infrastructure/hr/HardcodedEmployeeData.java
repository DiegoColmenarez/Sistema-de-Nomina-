package com.nomina.infrastructure.hr;

import com.nomina.application.dto.CommissionContract;
import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.dto.HourlyContract;
import com.nomina.application.dto.SalariedContract;
import com.nomina.application.dto.TemporaryContract;
import com.nomina.application.ports.out.EmployeeDataPort;
import com.nomina.domain.vo.Money;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
/**
 * Simula la API externa de RR. HH.: entrega a Nómina los contratos de 15 empleados de ejemplo
 * (4 asalariados, 4 por horas, 4 por comisión y 3 temporales). Todos tienen el mismo salario base;
 * la variedad está en la fecha de ingreso y en la aceptación del fondo de ahorro. Los ids son fijos para que las
 * nóminas guardadas en la base de datos sigan apuntando a empleados válidos tras reiniciar.
 *
 * Ids: 01-04 asalariados, 05-08 por horas, 09-12 por comisión, 13-15 temporales.
 */
@Component
public final class HardcodedEmployeeData implements EmployeeDataPort {

    // Según las reglas de negocio, todos los empleados comparten el mismo salario base y la misma tarifa.
    private static final Money BASE_SALARY = money("1750905");
    private static final Money HOURLY_RATE = money("8338");

    private static final List<EmployeeContract> EMPLOYEES = List.of(
            // Asalariados
            new SalariedContract(id(1), "Laura Gómez Pérez", LocalDate.of(2018, 3, 12), BASE_SALARY),
            new SalariedContract(id(2), "Andrés Felipe Rojas", LocalDate.of(2020, 8, 1), BASE_SALARY),
            new SalariedContract(id(3), "Valentina Ortiz Castro", LocalDate.of(2024, 2, 15), BASE_SALARY),
            new SalariedContract(id(4), "Camilo Andrés Mendoza", LocalDate.of(2026, 3, 1), BASE_SALARY),

            // Por horas
            new HourlyContract(id(5), "Sofía Herrera Duarte", LocalDate.of(2019, 5, 20), HOURLY_RATE, true),
            new HourlyContract(id(6), "Juan David Salcedo", LocalDate.of(2025, 1, 10), HOURLY_RATE, true),
            new HourlyContract(id(7), "Mariana Pacheco Ruiz", LocalDate.of(2021, 9, 6), HOURLY_RATE, false),
            new HourlyContract(id(8), "Esteban Quintero León", LocalDate.of(2026, 6, 1), HOURLY_RATE, false),

            // Por comisión
            new CommissionContract(id(9), "Daniela Arias Mejía", BASE_SALARY),
            new CommissionContract(id(10), "Sebastián Molina Vega", BASE_SALARY),
            new CommissionContract(id(11), "Paula Andrea Cárdenas", BASE_SALARY),
            new CommissionContract(id(12), "Ricardo Torres Navarro", BASE_SALARY),

            // Temporales
            new TemporaryContract(id(13), "Natalia Beltrán Ospina", BASE_SALARY),
            new TemporaryContract(id(14), "Felipe Cano Restrepo", BASE_SALARY),
            new TemporaryContract(id(15), "Isabela Fonseca Díaz", BASE_SALARY));

    @Override
    public Optional<EmployeeContract> findById(UUID employeeId) {
        return EMPLOYEES.stream().filter(c -> c.employeeId().equals(employeeId)).findFirst();
    }

    @Override
    public List<EmployeeContract> findAll() {
        return EMPLOYEES;
    }

    private static UUID id(int number) {
        return UUID.fromString(String.format("00000000-0000-0000-0000-%012d", number));
    }

    private static Money money(String amount) {
        return new Money(amount);
    }
}