package com.nomina.application.usecase;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.query.ListPayrollsQuery;
import com.nomina.application.ports.in.ListPayrollsUseCase;
import com.nomina.application.ports.out.LoadPayrollPort;
import java.util.List;
import java.util.Objects;

public final class ListPayrollsService implements ListPayrollsUseCase {

    private final LoadPayrollPort payrolls;

    public ListPayrollsService(LoadPayrollPort payrolls) {
        this.payrolls = Objects.requireNonNull(payrolls);
    }

    @Override
    public List<PayrollResult> execute(ListPayrollsQuery query) {
        return payrolls.findByEmployee(query.employeeId());
    }
}