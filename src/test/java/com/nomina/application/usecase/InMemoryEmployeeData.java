package com.nomina.application.usecase;

import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.ports.out.EmployeeDataPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Doble de prueba: imita lo que RR. HH. entrega a Nómina. */
class InMemoryEmployeeData implements EmployeeDataPort {

    private final List<EmployeeContract> contracts;

    InMemoryEmployeeData(EmployeeContract... contracts) {
        this.contracts = List.of(contracts);
    }

    @Override
    public Optional<EmployeeContract> findById(UUID employeeId) {
        return contracts.stream().filter(c -> c.employeeId().equals(employeeId)).findFirst();
    }

    @Override
    public List<EmployeeContract> findAll() {
        return contracts;
    }
}