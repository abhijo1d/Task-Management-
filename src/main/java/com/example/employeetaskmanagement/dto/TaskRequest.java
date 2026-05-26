package com.example.employeetaskmanagement.dto;

import com.example.employeetaskmanagement.model.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(max = 120, message = "Task title must not exceed 120 characters")
        String title,

        @Size(max = 1000, message = "Task description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Task status is required")
        TaskStatus status,

        @NotBlank(message = "Priority is required")
        @Size(max = 30, message = "Priority must not exceed 30 characters")
        String priority,

        @FutureOrPresent(message = "Due date must be today or a future date")
        LocalDate dueDate,

        Long employeeId
) {
}
