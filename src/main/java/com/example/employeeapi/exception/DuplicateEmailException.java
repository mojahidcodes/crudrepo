package com.example.employeeapi.exception;

/**
 * Thrown when an attempt is made to create or update an Employee
 * with an email address that already exists in the system.
 *
 * <p>Handled centrally by {@link GlobalExceptionHandler} which maps
 * it to an HTTP 409 Conflict response.</p>
 */
public class DuplicateEmailException extends RuntimeException {

    private final String email;

    /**
     * Constructs a new DuplicateEmailException for the given email address.
     *
     * @param email the duplicate email that triggered the exception
     */
    public DuplicateEmailException(String email) {
        super("Employee with email '" + email + "' already exists");
        this.email = email;
    }

    /**
     * Returns the duplicate email address that caused this exception.
     *
     * @return the offending email
     */
    public String getEmail() {
        return email;
    }
}
