package com.nomina.infrastructure.adapter.hr;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class HrContractMapperTest {

    private final HrContractMapper mapper = new HrContractMapper();

    private HrEmployeeResponse withContractType(String contractType) {
        return new HrEmployeeResponse(UUID.randomUUID(), "Ana", contractType,
                LocalDate.of(2020, 1, 1), null, null, null, false);
    }

    @Test
    void sinTipoDeContratoLanzaHrIntegrationException() {
        assertThrows(HrIntegrationException.class, () -> mapper.toContract(withContractType(null)));
        assertThrows(HrIntegrationException.class, () -> mapper.toContract(withContractType(" ")));
    }

    @Test
    void conTipoDeContratoDesconocidoLanzaHrIntegrationException() {
        assertThrows(HrIntegrationException.class, () -> mapper.toContract(withContractType("FREELANCE")));
    }
}