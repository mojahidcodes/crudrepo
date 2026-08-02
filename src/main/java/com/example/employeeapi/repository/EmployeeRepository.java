package com.example.employeeapi.repository;

import com.example.employeeapi.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Employee} entities.
 *
 * <p>Provides standard CRUD operations inherited from {@link JpaRepository}
 * as well as derived query methods for department-based lookups and
 * email-based duplicate checks.</p>
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Retrieves all employees belonging to the given department.
     *
     * @param department the department name to filter by (must not be {@code null})
     * @return a list of employees in the specified department; an empty list if none found
     */
    List<Employee> findByDepartment(String department);

    /**
     * Retrieves a paginated subset of employees belonging to the given department.
     *
     * @param department the department name to filter by (must not be {@code null})
     * @param pageable   the pagination and sorting information
     * @return a page of employees in the specified department
     */
    Page<Employee> findByDepartment(String department, Pageable pageable);

    /**
     * Checks whether an employee with the given email address already exists.
     * Useful for enforcing unique email constraints at the service layer
     * before persisting a new or updated entity.
     *
     * @param email the email address to check (must not be {@code null})
     * @return {@code true} if an employee with the given email exists, {@code false} otherwise
     */
    boolean existsByEmail(String email);
}
