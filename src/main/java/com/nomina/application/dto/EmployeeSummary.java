package com.nomina.application.dto;

import java.util.UUID;

public record EmployeeSummary(UUID id, String name, EmployeeType type) {}