package com.nomina.application.usecase;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.query.GetPayrollQuery;
import com.nomina.application.ports.in.GetPayrollUseCase;
import com.nomina.application.ports.out.LoadPayrollPort;
import com.nomina.domain.exceptions.PayrollNotFoundException;
import java.util.Objects;

public final class GetPayrollService implements GetPayrollUseCase {

    private final LoadPayrollPort payrolls;

    public GetPayrollService(LoadPayrollPort payrolls) {
        this.payrolls = Objects.requireNonNull(payrolls);
    }

    @Override
    public PayrollResult execute(GetPayrollQuery query) {
        return payrolls.findByEmployeeAndPeriod(query.employeeId(), query.period())
                .orElseThrow(() -> PayrollNotFoundException.forEmployeeAndPeriod(query.employeeId(), query.period()));
    }
}