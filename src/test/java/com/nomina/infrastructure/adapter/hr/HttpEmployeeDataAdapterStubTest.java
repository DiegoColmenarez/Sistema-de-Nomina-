package com.nomina.infrastructure.adapter.hr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.dto.HourlyContract;
import com.nomina.application.dto.SalariedContract;
import com.nomina.domain.vo.Money;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class HttpEmployeeDataAdapterStubTest {

    private final HttpEmployeeDataAdapter adapter = new HttpEmployeeDataAdapter(
            RestClient.builder()
                    .baseUrl("http://rrhh.simulado")
                    .requestInterceptor(new HrStubInterceptor())
                    .build(),
            new HrContractMapper());

    @Test
    void elJsonSimuladoLlegaComoContratoDeDominio() {
        UUID ana = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID luis = UUID.fromString("22222222-2222-2222-2222-222222222222");

        SalariedContract salaried = assertInstanceOf(SalariedContract.class, adapter.findById(ana).orElseThrow());
        assertEquals("Ana Gómez", salaried.name());
        assertEquals(new Money("1750905"), salaried.monthlySalary());

        HourlyContract hourly = assertInstanceOf(HourlyContract.class, adapter.findById(luis).orElseThrow());
        assertEquals(new Money("8338"), hourly.hourlyRate());
        assertTrue(hourly.acceptsSavingsFund());
    }

    @Test
    void unIdDesconocidoDevuelveVacio() {
        Optional<EmployeeContract> result = adapter.findById(UUID.randomUUID());

        assertTrue(result.isEmpty());
    }
}