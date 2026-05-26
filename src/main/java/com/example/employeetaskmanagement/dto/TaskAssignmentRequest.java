package com.example.employeetaskmanagement.dto;

import jakarta.validation.constraints.NotNull;

public record TaskAssignmentRequest(
        @NotNull(message = "Employee ID is required")
        Long employeeId
) {
}
