package com.nomina.infrastructure.config;

import com.nomina.application.factory.PayrollCalculatorFactory;
import com.nomina.application.ports.in.GeneratePayrollUseCase;
import com.nomina.application.ports.in.GetPayrollUseCase;
import com.nomina.application.ports.in.ListPayrollsUseCase;
import com.nomina.application.ports.out.EmployeeDataPort;
import com.nomina.application.ports.out.LoadPayrollPort;
import com.nomina.application.ports.out.SavePayrollPort;
import com.nomina.application.usecase.GeneratePayrollService;
import com.nomina.application.usecase.GetPayrollService;
import com.nomina.application.usecase.ListPayrollsService;
import com.nomina.infrastructure.adapter.hr.HrContractMapper;
import com.nomina.infrastructure.adapter.hr.HrStubInterceptor;
import com.nomina.infrastructure.adapter.hr.HttpEmployeeDataAdapter;
import com.nomina.infrastructure.adapter.persistence.SqlPayrollRepository;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BeanConfig {

    @Bean
    PayrollCalculatorFactory payrollCalculatorFactory() {
        return new PayrollCalculatorFactory();
    }

    // ---------- Persistencia ----------

    // Un solo adaptador SQL que implementa SavePayrollPort y LoadPayrollPort
    @Bean
    SqlPayrollRepository sqlPayrollRepository(DataSource dataSource) {
        return new SqlPayrollRepository(dataSource);
    }

    // ---------- Integración con RR. HH. (simulada) ----------

    @Bean
    HrContractMapper hrContractMapper() {
        return new HrContractMapper();
    }

    // Activo por defecto. Con hr.stub.enabled=false hay que definir el EmployeeDataPort real.
    @Bean
    @ConditionalOnProperty(name = "hr.stub.enabled", havingValue = "true", matchIfMissing = true)
    EmployeeDataPort employeeDataPort(HrContractMapper mapper) {
        RestClient restClient = RestClient.builder()
                .baseUrl("http://rrhh.simulado")   // nunca se usa: el interceptor responde antes
                .requestInterceptor(new HrStubInterceptor())
                .build();
        return new HttpEmployeeDataAdapter(restClient, mapper);
    }

    // ---------- Casos de uso ----------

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