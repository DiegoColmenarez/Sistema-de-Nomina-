package com.nomina.application.usecase;

import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.command.GeneratePayrollCommand;
import com.nomina.application.factory.PayrollCalculatorFactory;
import com.nomina.application.ports.in.GeneratePayrollUseCase;
import com.nomina.application.ports.out.EmployeeDataPort;
import com.nomina.application.ports.out.SavePayrollPort;
import com.nomina.domain.exceptions.EmployeeNotFoundException;
import com.nomina.domain.exceptions.PayrollAlreadyGeneratedException;
import com.nomina.domain.model.Employee;
import com.nomina.domain.vo.Payroll;
import java.util.Objects;
import java.util.UUID;

public final class GeneratePayrollService implements GeneratePayrollUseCase {

    private final EmployeeDataPort employees;
    private final SavePayrollPort storage;
    private final PayrollCalculatorFactory factory;

    public GeneratePayrollService(EmployeeDataPort employees, SavePayrollPort storage,
                                  PayrollCalculatorFactory factory) {
        this.employees = Objects.requireNonNull(employees);
        this.storage = Objects.requireNonNull(storage);
        this.factory = Objects.requireNonNull(factory);
    }

    @Override
    public PayrollResult execute(GeneratePayrollCommand command) {
        EmployeeContract contract = employees.findById(command.employeeId())
                .orElseThrow(() -> EmployeeNotFoundException.withId(command.employeeId()));

        if (storage.existsByEmployeeAndPeriod(command.employeeId(), command.period())) {
            throw PayrollAlreadyGeneratedException.forEmployeeAndPeriod(command.employeeId(), command.period());
        }

        Employee employee = new Employee(contract.employeeId(), contract.name(),
                factory.create(contract, command));
        Payroll payroll = employee.generatePayroll();

        PayrollResult result = new PayrollResult(UUID.randomUUID(), employee.id(), employee.name(),
                command.period(), payroll.gross(), payroll.bonuses(), payroll.benefits(),
                payroll.deductions(), payroll.net());

        storage.save(result);
        return result;
    }
}