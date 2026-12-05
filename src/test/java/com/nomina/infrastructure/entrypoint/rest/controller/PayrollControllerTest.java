package com.nomina.infrastructure.entrypoint.rest.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.nomina.application.dto.PayrollResult;
import com.nomina.application.dto.command.GeneratePayrollCommand;
import com.nomina.application.dto.query.GetPayrollQuery;
import com.nomina.application.dto.query.ListPayrollsQuery;
import com.nomina.application.ports.in.GeneratePayrollUseCase;
import com.nomina.application.ports.in.GetPayrollUseCase;
import com.nomina.application.ports.in.ListPayrollsUseCase;
import com.nomina.domain.exceptions.EmployeeNotFoundException;
import com.nomina.domain.exceptions.InvalidHoursWorkedException;
import com.nomina.domain.exceptions.PayrollAlreadyGeneratedException;
import com.nomina.domain.vo.Money;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import com.nomina.infrastructure.entrypoint.rest.advice.RestExceptionHandler;
import com.nomina.infrastructure.entrypoint.rest.mapper.PayrollRestMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class PayrollControllerTest {

    private static final UUID EMPLOYEE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final YearMonth PERIOD = YearMonth.of(2026, 11);
    private static final String URL = "/api/employees/" + EMPLOYEE + "/payrolls";

    private final GeneratePayrollUseCase generate = mock(GeneratePayrollUseCase.class);
    private final GetPayrollUseCase getOne = mock(GetPayrollUseCase.class);
    private final ListPayrollsUseCase list = mock(ListPayrollsUseCase.class);

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new PayrollController(generate, getOne, list, new PayrollRestMapper()))
            .setControllerAdvice(new RestExceptionHandler())
            .build();

    private PayrollResult payroll() {
        return new PayrollResult(UUID.randomUUID(), EMPLOYEE, "Ana", PERIOD,
                new Money("1750905"), new Money("175090.50"), new Money("1000000"),
                new Money("70036.20"), new Money("2855959.30"));
    }

    private String body(String json) {
        return json;
    }

    @Test
    void generarDevuelve201ConLocationYNomina() throws Exception {
        when(generate.execute(any(GeneratePayrollCommand.class))).thenReturn(payroll());

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body("{\"period\":\"2026-11\"}")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/payrolls/2026-11")))
                .andExpect(jsonPath("$.employeeName").value("Ana"))
                .andExpect(jsonPath("$.period").value("2026-11"));
    }

    @Test
    void empleadoInexistenteDevuelve404() throws Exception {
        when(generate.execute(any(GeneratePayrollCommand.class))).thenThrow(EmployeeNotFoundException.withId(EMPLOYEE));

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body("{\"period\":\"2026-11\"}")))
                .andExpect(status().isNotFound());
    }

    @Test
    void nominaYaGeneradaDevuelve409() throws Exception {
        when(generate.execute(any(GeneratePayrollCommand.class)))
                .thenThrow(PayrollAlreadyGeneratedException.forEmployeeAndPeriod(EMPLOYEE, PERIOD));

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body("{\"period\":\"2026-11\"}")))
                .andExpect(status().isConflict());
    }

    @Test
    void reglaDeNegocioIncumplidaDevuelve422() throws Exception {
        when(generate.execute(any(GeneratePayrollCommand.class)))
                .thenThrow(InvalidHoursWorkedException.negativeValue());

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(body("{\"period\":\"2026-11\",\"hoursWorked\":-5}")))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void sinPeriodoDevuelve400() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body("{}")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void consultarYListarDevuelven200() throws Exception {
        when(getOne.execute(any(GetPayrollQuery.class))).thenReturn(payroll());
        when(list.execute(any(ListPayrollsQuery.class))).thenReturn(List.of(payroll()));

        mvc.perform(get(URL + "/2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeName").value("Ana"));

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}