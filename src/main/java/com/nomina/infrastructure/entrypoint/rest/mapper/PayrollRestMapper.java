package com.nomina.infrastructure.entrypoint.rest.mapper;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.command.GeneratePayrollCommand;
import com.nomina.application.dto.query.GetPayrollQuery;
import com.nomina.application.dto.query.ListPayrollsQuery;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import com.nomina.infrastructure.entrypoint.rest.dto.request.GeneratePayrollRequest;
import com.nomina.infrastructure.entrypoint.rest.dto.response.PayrollResponse;
import org.springframework.stereotype.Component;

@Component
public class PayrollRestMapper {

    public GeneratePayrollCommand toCommand(UUID employeeId, GeneratePayrollRequest request) {
        return new GeneratePayrollCommand(
                employeeId, request.period(), request.hoursWorked(), request.sales());
    }

    public GetPayrollQuery toQuery(UUID employeeId, YearMonth period) {
        return new GetPayrollQuery(employeeId, period);
    }

    public ListPayrollsQuery toQuery(UUID employeeId) {
        return new ListPayrollsQuery(employeeId);
    }

    public PayrollResponse toResponse(PayrollResult result) {
        return new PayrollResponse(
                result.id(),
                result.employeeId(),
                result.employeeName(),
                result.period(),
                result.gross().amount(),
                result.bonuses().amount(),
                result.benefits().amount(),
                result.deductions().amount(),
                result.net().amount());
    }

    public List<PayrollResponse> toResponse(List<PayrollResult> results) {
        return results.stream().map(this::toResponse).toList();
    }
}
