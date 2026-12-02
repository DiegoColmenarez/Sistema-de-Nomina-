package application.usecase;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.query.ListPayrollsQuery;
import com.nomina.application.usecase.ListPayrollsService;
import com.nomina.application.usecase.ListPayrollsUseCase;
import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListPayrollsServiceTest {

    private final InMemoryPayrollStore store = new InMemoryPayrollStore();
    private final ListPayrollsUseCase useCase = new ListPayrollsService(store);

    @Test
    void listaLasNominasDelEmpleadoDeLaMasRecienteALaMasAntigua() {
        UUID employeeId = UUID.randomUUID();
        PayrollResult september = PayrollSamples.payroll(employeeId, YearMonth.of(2026, 9));
        PayrollResult november = PayrollSamples.payroll(employeeId, YearMonth.of(2026, 11));
        PayrollResult october = PayrollSamples.payroll(employeeId, YearMonth.of(2026, 10));
        store.save(september);
        store.save(november);
        store.save(october);

        List<PayrollResult> result = useCase.execute(new ListPayrollsQuery(employeeId));

        assertEquals(List.of(november, october, september), result);
    }

    @Test
    void noIncluyeLasNominasDeOtrosEmpleados() {
        UUID employeeId = UUID.randomUUID();
        PayrollResult mine = PayrollSamples.payroll(employeeId, YearMonth.of(2026, 11));
        store.save(mine);
        store.save(PayrollSamples.payroll(UUID.randomUUID(), YearMonth.of(2026, 11)));

        assertEquals(List.of(mine), useCase.execute(new ListPayrollsQuery(employeeId)));
    }

    @Test
    void siElEmpleadoNoTieneNominasDevuelveListaVacia() {
        assertTrue(useCase.execute(new ListPayrollsQuery(UUID.randomUUID())).isEmpty());
    }
}