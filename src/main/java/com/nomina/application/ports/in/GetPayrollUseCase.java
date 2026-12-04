package com.nomina.application.ports.in;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.query.GetPayrollQuery;

public interface GetPayrollUseCase {
    PayrollResult execute(GetPayrollQuery query);
}