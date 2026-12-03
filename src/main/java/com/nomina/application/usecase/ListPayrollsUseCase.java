package com.nomina.application.usecase;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.query.ListPayrollsQuery;
import java.util.List;

public interface ListPayrollsUseCase {
    List<PayrollResult> execute(ListPayrollsQuery query);
}