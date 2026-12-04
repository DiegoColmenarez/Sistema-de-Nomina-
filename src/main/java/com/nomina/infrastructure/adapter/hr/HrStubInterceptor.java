package com.nomina.infrastructure.adapter.hr;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class HrStubInterceptor implements ClientHttpRequestInterceptor {

    private static final Pattern BY_ID = Pattern.compile("^/employees/([0-9a-fA-F-]{36})$");

    // Los nombres de los campos coinciden con HrEmployeeResponse.
    private static final Map<String, String> EMPLOYEES = new LinkedHashMap<>();

    static {
        EMPLOYEES.put("11111111-1111-1111-1111-111111111111", """
                {"employeeId":"11111111-1111-1111-1111-111111111111","name":"Ana Gómez",
                 "contractType":"SALARIED","hireDate":"2020-01-01","monthlySalary":1750905,
                 "baseSalary":null,"hourlyRate":null,"acceptsSavingsFund":false}""");
        EMPLOYEES.put("22222222-2222-2222-2222-222222222222", """
                {"employeeId":"22222222-2222-2222-2222-222222222222","name":"Luis Pérez",
                 "contractType":"HOURLY","hireDate":"2024-01-01","monthlySalary":null,
                 "baseSalary":null,"hourlyRate":8338,"acceptsSavingsFund":true}""");
        EMPLOYEES.put("33333333-3333-3333-3333-333333333333", """
                {"employeeId":"33333333-3333-3333-3333-333333333333","name":"Marta Ruiz",
                 "contractType":"COMMISSION","hireDate":"2022-03-15","monthlySalary":null,
                 "baseSalary":1750905,"hourlyRate":null,"acceptsSavingsFund":false}""");
        EMPLOYEES.put("44444444-4444-4444-4444-444444444444", """
                {"employeeId":"44444444-4444-4444-4444-444444444444","name":"Carlos Díaz",
                 "contractType":"TEMPORARY","hireDate":"2026-06-01","monthlySalary":1750905,
                 "baseSalary":null,"hourlyRate":null,"acceptsSavingsFund":false}""");
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                        ClientHttpRequestExecution execution) {
        if (!HttpMethod.GET.equals(request.getMethod())) {
            return json(HttpStatus.METHOD_NOT_ALLOWED, "{}");
        }

        String path = request.getURI().getPath();

        if ("/employees".equals(path)) {
            return json(HttpStatus.OK, "[" + String.join(",", EMPLOYEES.values()) + "]");
        }

        Matcher matcher = BY_ID.matcher(path);
        if (matcher.matches()) {
            String employee = EMPLOYEES.get(matcher.group(1).toLowerCase());
            return employee != null
                    ? json(HttpStatus.OK, employee)
                    : json(HttpStatus.NOT_FOUND, "{}");   // el adaptador lo convierte en Optional.empty()
        }

        return json(HttpStatus.NOT_FOUND, "{}");
    }

    private static ClientHttpResponse json(HttpStatus status, String body) {
        return new StubResponse(status, body);
    }

    private static final class StubResponse implements ClientHttpResponse {

        private final HttpStatus status;
        private final byte[] body;

        private StubResponse(HttpStatus status, String body) {
            this.status = status;
            this.body = body.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public HttpStatusCode getStatusCode() {
            return status;
        }

        @Override
        public String getStatusText() {
            return status.getReasonPhrase();
        }

        @Override
        public HttpHeaders getHeaders() {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            return headers;
        }

        @Override
        public InputStream getBody() {
            return new ByteArrayInputStream(body);
        }

        @Override
        public void close() {
        }
    }
}