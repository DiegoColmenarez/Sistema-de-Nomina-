package com.nomina.application.usecase;

import com.nomina.application.dto.EmployeeSummary;
import com.nomina.application.ports.out.EmployeeDataPort;
import java.util.List;
import java.util.Objects;

public final class ListEmployeesService implements ListEmployeesUseCase {

    private final EmployeeDataPort employees;

    public ListEmployeesService(EmployeeDataPort employees) {
        this.employees = Objects.requireNonNull(employees);
    }

    @Override
    public List<EmployeeSummary> execute() {
        return employees.findAll().stream()
                .map(c -> new EmployeeSummary(c.employeeId(), c.name(), c.type()))
                .toList();
    }
}