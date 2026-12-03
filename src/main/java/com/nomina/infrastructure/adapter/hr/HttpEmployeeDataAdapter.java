package com.nomina.infrastructure.adapter.hr;

import com.nomina.application.dto.EmployeeContract;
import com.nomina.application.ports.out.EmployeeDataPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class HttpEmployeeDataAdapter implements EmployeeDataPort {

    private final RestClient restClient;
    private final HrContractMapper mapper;

    public HttpEmployeeDataAdapter(RestClient restClient, HrContractMapper mapper) {
        this.restClient = restClient;
        this.mapper = mapper;
    }

    @Override
    public Optional<EmployeeContract> findById(UUID employeeId) {
        try {
            HrEmployeeResponse response = restClient.get()
                    .uri("/employees/{id}", employeeId)
                    .retrieve()
                    .body(HrEmployeeResponse.class);

            return Optional.ofNullable(response).map(mapper::toContract);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw HrIntegrationException.requestFailed(employeeId, e);
        } catch (RestClientException e) {
            throw HrIntegrationException.requestFailed(employeeId, e);
        }
    }

    @Override
    public List<EmployeeContract> findAll() {
        try {
            List<HrEmployeeResponse> responses = restClient.get()
                    .uri("/employees")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (responses == null) {
                return List.of();
            }

            return responses.stream()
                    .map(mapper::toContract)
                    .toList();
        } catch (RestClientException e) {
            throw HrIntegrationException.fetchAllFailed(e);
        }
    }
}