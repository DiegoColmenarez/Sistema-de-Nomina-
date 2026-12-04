package com.nomina.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.command.GeneratePayrollCommand;
import com.nomina.application.factory.PayrollCalculatorFactory;
import com.nomina.application.ports.in.GeneratePayrollUseCase;
import com.nomina.domain.vo.Money;
import com.nomina.infrastructure.adapter.hr.HrContractMapper;
import com.nomina.infrastructure.adapter.hr.HrStubInterceptor;
import com.nomina.infrastructure.adapter.hr.HttpEmployeeDataAdapter;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class PayrollWithHrStubTest {

    private static final YearMonth PERIOD = YearMonth.of(2026, 11);

    private final InMemoryPayrollStore store = new InMemoryPayrollStore();
    private final GeneratePayrollUseCase useCase = new GeneratePayrollService(
            new HttpEmployeeDataAdapter(
                    RestClient.builder()
                            .baseUrl("http://rrhh.simulado")
                            .requestInterceptor(new HrStubInterceptor())
                            .build(),
                    new HrContractMapper()),
            store,
            new PayrollCalculatorFactory());

    private PayrollResult generate(String employeeId, Integer hours, BigDecimal sales) {
        return useCase.execute(
                new GeneratePayrollCommand(UUID.fromString(employeeId), PERIOD, hours, sales));
    }

    @Test
    void asalariado() {
        PayrollResult r = generate("11111111-1111-1111-1111-111111111111", null, null);

        assertEquals(new Money("175090.50"), r.bonuses());
        assertEquals(new Money("2855959.30"), r.net());
    }

    @Test
    void porHoras() {
        PayrollResult r = generate("22222222-2222-2222-2222-222222222222", 45, null);

        assertEquals(new Money("396055"), r.gross());
        assertEquals(new Money("388133.90"), r.net());
    }

    @Test
    void porComision() {
        PayrollResult r = generate("33333333-3333-3333-3333-333333333333", null, new BigDecimal("30000000"));

        assertEquals(new Money("2650905"), r.gross());
        assertEquals(new Money("3544868.80"), r.net());
    }

    @Test
    void temporalYQuedaGuardada() {
        PayrollResult r = generate("44444444-4444-4444-4444-444444444444", null, null);

        assertEquals(new Money("1680868.80"), r.net());
        assertEquals(r, store.all().get(0));
    }
}