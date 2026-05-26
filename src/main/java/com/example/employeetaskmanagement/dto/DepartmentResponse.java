package com.example.employeetaskmanagement.dto;

public record DepartmentResponse(
        Long id,
        String name,
        String description,
        long employeeCount
) {
}
