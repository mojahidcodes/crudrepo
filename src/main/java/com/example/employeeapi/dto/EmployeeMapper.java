package com.example.employeeapi.dto;

import com.example.employeeapi.entity.Employee;
import org.springframework.stereotype.Component;

/**
 * Manual mapper between {@link Employee} JPA entity and its DTOs.
 *
 * <p>Implemented by hand (no MapStruct) to keep the build lean and
 * to avoid an extra annotation-processor dependency. Registered as a
 * Spring {@code @Component} so it can be constructor-injected into
 * the service layer.</p>
 */
@Component
public class EmployeeMapper {

    /**
     * Convert an incoming {@link EmployeeRequest} DTO into a new,
     * unmanaged {@link Employee} entity. The {@code id} is intentionally
     * not copied so the JPA provider will assign one on persist.
     *
     * @param req the request payload (must not be {@code null})
     * @return a freshly built {@link Employee} (never {@code null})
     */
    public Employee toEntity(EmployeeRequest req) {
        if (req == null) {
            return null;
        }
        Employee employee = new Employee();
        employee.setFirstName(req.getFirstName());
        employee.setLastName(req.getLastName());
        employee.setEmail(req.getEmail());
        employee.setDepartment(req.getDepartment());
        employee.setPosition(req.getPosition());
        employee.setSalary(req.getSalary());
        employee.setHireDate(req.getHireDate());
        return employee;
    }

    /**
     * Convert a persisted {@link Employee} entity into an outbound
     * {@link EmployeeResponse} DTO suitable for serialization to JSON.
     *
     * @param e the managed entity (must not be {@code null})
     * @return a populated response DTO (never {@code null})
     */
    public EmployeeResponse toResponse(Employee e) {
        if (e == null) {
            return null;
        }
        EmployeeResponse response = new EmployeeResponse();
        response.setId(e.getId());
        response.setFirstName(e.getFirstName());
        response.setLastName(e.getLastName());
        response.setEmail(e.getEmail());
        response.setDepartment(e.getDepartment());
        response.setPosition(e.getPosition());
        response.setSalary(e.getSalary());
        response.setHireDate(e.getHireDate());
        return response;
    }

    /**
     * Mutate an existing managed {@link Employee} in-place using the
     * values from an {@link EmployeeRequest}. Used for PUT updates so
     * that JPA-managed fields (e.g. {@code id}, audit/version columns)
     * and lifecycle state are preserved, and the persistent context
     * does not see a detached replacement entity.
     *
     * @param req the incoming request payload (may be {@code null})
     * @param e   the managed entity to update (may be {@code null})
     */
    public void updateEntityFromRequest(EmployeeRequest req, Employee e) {
        if (req == null || e == null) {
            return;
        }
        e.setFirstName(req.getFirstName());
        e.setLastName(req.getLastName());
        e.setEmail(req.getEmail());
        e.setDepartment(req.getDepartment());
        e.setPosition(req.getPosition());
        e.setSalary(req.getSalary());
        e.setHireDate(req.getHireDate());
    }
}
