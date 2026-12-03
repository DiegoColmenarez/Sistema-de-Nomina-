package com.nomina.infrastructure.adapter.hr;

import com.nomina.application.dto.CommissionContract;
import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.dto.HourlyContract;
import com.nomina.application.dto.SalariedContract;
import com.nomina.application.dto.TemporaryContract;
import com.nomina.domain.vo.Money;

public class HrContractMapper {

    public EmployeeContract toContract(HrEmployeeResponse hr) {
        if (hr.contractType() == null || hr.contractType().isBlank()) {
            throw HrIntegrationException.missingContractType(hr.employeeId());
        }

        return switch (hr.contractType().toUpperCase()) {
            case "SALARIED" -> new SalariedContract(
                    hr.employeeId(),
                    hr.name(),
                    hr.hireDate(),
                    new Money(hr.monthlySalary())
            );
            case "HOURLY" -> new HourlyContract(
                    hr.employeeId(),
                    hr.name(),
                    hr.hireDate(),
                    new Money(hr.hourlyRate()),
                    hr.acceptsSavingsFund()
            );
            case "COMMISSION" -> new CommissionContract(
                    hr.employeeId(),
                    hr.name(),
                    new Money(hr.baseSalary())
            );
            case "TEMPORARY" -> new TemporaryContract(
                    hr.employeeId(),
                    hr.name(),
                    new Money(hr.monthlySalary())
            );
            default -> throw HrIntegrationException.unsupportedContractType(hr.contractType());
        };
    }
}