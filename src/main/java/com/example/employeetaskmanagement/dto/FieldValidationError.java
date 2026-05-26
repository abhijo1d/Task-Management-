package com.example.employeetaskmanagement.dto;

public record FieldValidationError(
        String field,
        String message
) {
}
