package com.example.employeeapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request payload for creating or updating an Employee.
 * Excludes server-managed fields such as id, createdAt, and updatedAt.
 */
public record EmployeeRequest(
        @NotBlank
        @Size(max = 50)
        String firstName,

        @NotBlank
        @Size(max = 50)
        String lastName,

        @NotBlank
        @Email
        @Size(max = 120)
        String email,

        @NotBlank
        @Size(max = 50)
        String department,

        @NotNull
        @Positive
        BigDecimal salary,

        @NotNull
        @PastOrPresent
        LocalDate hireDate
) {
}
