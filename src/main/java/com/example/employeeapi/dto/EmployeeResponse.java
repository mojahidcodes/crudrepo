package com.example.employeeapi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Outbound DTO representing an Employee in API responses.
 * Pure data shape with no validation annotations.
 */
public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String department,
        BigDecimal salary,
        LocalDate hireDate
) {
}
