package com.example.employeeapi.service;

import com.example.employeeapi.dto.EmployeeRequest;
import com.example.employeeapi.dto.EmployeeResponse;
import com.example.employeeapi.exception.DuplicateEmailException;
import com.example.employeeapi.exception.ResourceNotFoundException;
import com.example.employeeapi.mapper.EmployeeMapper;
import com.example.employeeapi.model.Employee;
import com.example.employeeapi.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for Employee CRUD operations.
 *
 * <p>Coordinates between the controller and the persistence layer, applying
 * business rules such as email uniqueness and translating domain
 * exceptions into well-known application exceptions that the global
 * exception handler can map to HTTP responses.</p>
 */
@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeService(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    /**
     * Creates a new employee after ensuring the supplied email is not
     * already in use.
     *
     * @param request the incoming payload
     * @return the persisted employee as a response DTO
     * @throws DuplicateEmailException if an employee with the same email exists
     */
    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(
                    "Employee with email '" + request.getEmail() + "' already exists");
        }
        Employee employee = employeeMapper.toEntity(request);
        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponse(saved);
    }

    /**
     * Retrieves a single employee by id.
     *
     * @param id the employee id
     * @return the employee as a response DTO
     * @throws ResourceNotFoundException if no employee exists with the given id
     */
    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));
        return employeeMapper.toResponse(employee);
    }

    /**
     * Returns a paginated list of employees, optionally filtered by department.
     *
     * @param department optional department filter; when {@code null} or blank
     *                   all employees are returned
     * @param pageable   pagination and sorting information
     * @return a page of employee response DTOs
     */
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> listAll(String department, Pageable pageable) {
        if (department != null && !department.isBlank()) {
            return employeeRepository.findByDepartment(department, pageable)
                    .map(employeeMapper::toResponse);
        }
        return employeeRepository.findAll(pageable)
                .map(employeeMapper::toResponse);
    }

    /**
     * Updates an existing employee. When the email is being changed, ensures
     * the new email is not already used by another employee.
     *
     * @param id      the id of the employee to update
     * @param request the new state for the employee
     * @return the updated employee as a response DTO
     * @throws ResourceNotFoundException if no employee exists with the given id
     * @throws DuplicateEmailException   if the new email is already in use
     */
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));

        if (!employee.getEmail().equalsIgnoreCase(request.getEmail())
                && employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(
                    "Employee with email '" + request.getEmail() + "' already exists");
        }

        employeeMapper.updateEntity(employee, request);
        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponse(saved);
    }

    /**
     * Deletes an employee by id.
     *
     * @param id the id of the employee to delete
     * @throws ResourceNotFoundException if no employee exists with the given id
     */
    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }
}
