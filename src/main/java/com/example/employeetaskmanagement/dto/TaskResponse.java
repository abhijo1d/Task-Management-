package com.example.employeetaskmanagement.dto;

import com.example.employeetaskmanagement.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        String priority,
        LocalDate dueDate,
        Long employeeId,
        String employeeName,
        Long departmentId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
