package com.nomina.application.usecase;

import com.nomina.application.dto.EmployeeSummary;
import java.util.List;

public interface ListEmployeesUseCase {
    List<EmployeeSummary> execute();
}