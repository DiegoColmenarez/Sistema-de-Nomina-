package com.nomina.infrastructure.config;

import com.nomina.application.factory.PayrollCalculatorFactory;
import com.nomina.application.ports.out.EmployeeDataPort;
import com.nomina.application.ports.out.LoadPayrollPort;
import com.nomina.application.ports.out.SavePayrollPort;
import com.nomina.application.usecase.GeneratePayrollService;
import com.nomina.application.ports.in.GeneratePayrollUseCase;
import com.nomina.application.usecase.GetPayrollService;
import com.nomina.application.ports.in.GetPayrollUseCase;
import com.nomina.application.usecase.ListPayrollsService;
import com.nomina.application.ports.in.ListPayrollsUseCase;
import com.nomina.infrastructure.adapter.persistence.SqlPayrollRepository;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    PayrollCalculatorFactory payrollCalculatorFactory() {
        return new PayrollCalculatorFactory();
    }

    // Un solo adaptador SQL que implementa SavePayrollPort y LoadPayrollPort
    @Bean
    SqlPayrollRepository sqlPayrollRepository(DataSource dataSource) {
        return new SqlPayrollRepository(dataSource);
    }

    // Lado de escritura (command)
    @Bean
    GeneratePayrollUseCase generatePayrollUseCase(EmployeeDataPort employees,
                                                  SavePayrollPort storage,
                                                  PayrollCalculatorFactory factory) {
        return new GeneratePayrollService(employees, storage, factory);
    }

    // Lado de lectura (query)
    @Bean
    GetPayrollUseCase getPayrollUseCase(LoadPayrollPort payrolls) {
        return new GetPayrollService(payrolls);
    }

    @Bean
    ListPayrollsUseCase listPayrollsUseCase(LoadPayrollPort payrolls) {
        return new ListPayrollsService(payrolls);
    }
}