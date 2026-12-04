package com.nomina.infrastructure.entrypoint.rest.controller;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.ports.in.GeneratePayrollUseCase;
import com.nomina.application.ports.in.GetPayrollUseCase;
import com.nomina.application.ports.in.ListPayrollsUseCase;
import com.nomina.infrastructure.entrypoint.rest.dto.request.GeneratePayrollRequest;
import com.nomina.infrastructure.entrypoint.rest.dto.response.PayrollResponse;
import com.nomina.infrastructure.entrypoint.rest.mapper.PayrollRestMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/employees/{employeeId}/payrolls")
public class PayrollController {

    private final GeneratePayrollUseCase generatePayroll;
    private final GetPayrollUseCase getPayroll;
    private final ListPayrollsUseCase listPayrolls;
    private final PayrollRestMapper mapper;

    public PayrollController(GeneratePayrollUseCase generatePayroll,
                             GetPayrollUseCase getPayroll,
                             ListPayrollsUseCase listPayrolls,
                             PayrollRestMapper mapper) {
        this.generatePayroll = generatePayroll;
        this.getPayroll = getPayroll;
        this.listPayrolls = listPayrolls;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PayrollResponse> generate(@PathVariable UUID employeeId,
                                                    @Valid @RequestBody GeneratePayrollRequest request) {
        PayrollResult result = generatePayroll.execute(mapper.toCommand(employeeId, request));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{period}")
                .buildAndExpand(result.period())
                .toUri();

        return ResponseEntity.created(location).body(mapper.toResponse(result));
    }

    @GetMapping
    public List<PayrollResponse> list(@PathVariable UUID employeeId) {
        return mapper.toResponse(listPayrolls.execute(mapper.toQuery(employeeId)));
    }

    @GetMapping("/{period}")
    public PayrollResponse get(@PathVariable UUID employeeId, @PathVariable YearMonth period) {
        return mapper.toResponse(getPayroll.execute(mapper.toQuery(employeeId, period)));
    }
}
