package application.usecase;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.query.GetPayrollQuery;
import com.nomina.application.usecase.GetPayrollService;
import com.nomina.application.usecase.GetPayrollUseCase;
import com.nomina.domain.exceptions.PayrollNotFoundException;
import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetPayrollServiceTest {

    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    private final InMemoryPayrollStore store = new InMemoryPayrollStore();
    private final GetPayrollUseCase useCase = new GetPayrollService(store);

    @Test
    void devuelveLaNominaDelEmpleadoEnEseMes() {
        UUID employeeId = UUID.randomUUID();
        PayrollResult saved = PayrollSamples.payroll(employeeId, NOVEMBER);
        store.save(saved);

        PayrollResult result = useCase.execute(new GetPayrollQuery(employeeId, NOVEMBER));

        assertEquals(saved, result);
    }

    @Test
    void siNoHayNominaEnEseMesLanzaPayrollNotFound() {
        UUID employeeId = UUID.randomUUID();
        store.save(PayrollSamples.payroll(employeeId, NOVEMBER));

        assertThrows(PayrollNotFoundException.class,
                () -> useCase.execute(new GetPayrollQuery(employeeId, YearMonth.of(2026, 10))));
    }

    @Test
    void noDevuelveLaNominaDeOtroEmpleado() {
        store.save(PayrollSamples.payroll(UUID.randomUUID(), NOVEMBER));

        assertThrows(PayrollNotFoundException.class,
                () -> useCase.execute(new GetPayrollQuery(UUID.randomUUID(), NOVEMBER)));
    }
}