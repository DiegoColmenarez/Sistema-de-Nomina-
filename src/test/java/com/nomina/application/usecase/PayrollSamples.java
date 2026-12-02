package com.nomina.application.usecase;

import com.nomina.application.dto.PayrollResult;
import com.nomina.domain.vo.Money;
import java.time.YearMonth;
import java.util.UUID;

final class PayrollSamples {

    private PayrollSamples() {}

    static PayrollResult payroll(UUID employeeId, YearMonth period) {
        return new PayrollResult(UUID.randomUUID(), employeeId, "Ana", period,
                new Money("1750905"), Money.ZERO, new Money("1000000"),
                new Money("70036.20"), new Money("2680868.80"));
    }
}