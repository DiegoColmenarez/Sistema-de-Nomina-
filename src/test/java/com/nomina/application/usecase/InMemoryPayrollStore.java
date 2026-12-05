package com.nomina.application.usecase;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.ports.out.LoadPayrollPort;
import com.nomina.application.ports.out.SavePayrollPort;
import com.nomina.domain.exceptions.PayrollAlreadyGeneratedException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Doble de prueba: imita la tabla payroll, incluida su restricción de unicidad. */
class InMemoryPayrollStore implements SavePayrollPort, LoadPayrollPort {

    private final List<PayrollResult> rows = new ArrayList<>();

    @Override
    public void save(PayrollResult result) {
        if (existsByEmployeeAndPeriod(result.employeeId(), result.period())) {
            throw PayrollAlreadyGeneratedException.forEmployeeAndPeriod(result.employeeId(), result.period());
        }
        rows.add(result);
    }

    @Override
    public boolean existsByEmployeeAndPeriod(UUID employeeId, YearMonth period) {
        return findByEmployeeAndPeriod(employeeId, period).isPresent();
    }

    @Override
    public Optional<PayrollResult> findByEmployeeAndPeriod(UUID employeeId, YearMonth period) {
        return rows.stream()
                .filter(r -> r.employeeId().equals(employeeId) && r.period().equals(period))
                .findFirst();
    }

    @Override
    public List<PayrollResult> findByEmployee(UUID employeeId) {
        return rows.stream()
                .filter(r -> r.employeeId().equals(employeeId))
                .sorted(Comparator.comparing(PayrollResult::period).reversed())
                .toList();
    }

    List<PayrollResult> all() {
        return List.copyOf(rows);
    }
}