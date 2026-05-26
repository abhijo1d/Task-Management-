package com.example.employeetaskmanagement.dto;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String jobTitle,
        Long departmentId,
        String departmentName,
        long taskCount
) {
}
