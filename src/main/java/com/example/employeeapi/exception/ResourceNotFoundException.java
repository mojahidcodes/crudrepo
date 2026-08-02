package com.example.employeeapi.exception;

/**
 * Custom exception thrown when an employee resource cannot be found
 * by the supplied identifier.
 *
 * <p>Extends {@link RuntimeException} so it is an unchecked exception,
 * allowing it to propagate naturally from the service/repository layers
 * and be translated into an HTTP 404 response by the global
 * {@code @ControllerAdvice} handler.</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new {@code ResourceNotFoundException} with a message
     * derived from the missing resource identifier.
     *
     * @param id the identifier of the resource that could not be located
     */
    public ResourceNotFoundException(Long id) {
        super(String.format("Employee resource not found for id=%d", id));
    }
}
