package com.example.employeeapi;

import com.example.employeeapi.dto.EmployeeRequest;
import com.example.employeeapi.model.Employee;
import com.example.employeeapi.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end integration tests for the Employee REST API exercised through
 * MockMvc against a real (in-memory H2) Spring context. Each test starts from
 * a clean database by deleting all rows in {@code @BeforeEach}.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:employeedb-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class EmployeeApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void cleanDatabase() {
        employeeRepository.deleteAll();
    }

    // ---------------------------------------------------------------------
    // POST /api/employees
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/employees returns 201 with Location header and JSON body on success")
    void createEmployee_returns201WithLocationAndBody() throws Exception {
        EmployeeRequest request = buildRequest(
            "John", "Doe", "john.doe@example.com", "Engineering", "Software Engineer");

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.firstName").value("John"))
            .andExpect(jsonPath("$.lastName").value("Doe"))
            .andExpect(jsonPath("$.email").value("john.doe@example.com"))
            .andExpect(jsonPath("$.department").value("Engineering"))
            .andExpect(jsonPath("$.position").value("Software Engineer"));
    }

    @Test
    @DisplayName("POST /api/employees returns 409 when email is already taken")
    void createEmployee_returns409OnDuplicateEmail() throws Exception {
        EmployeeRequest request = buildRequest(
            "Bob", "Brown", "bob.brown@example.com", "Sales", "Account Executive");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /api/employees returns 400 with fieldErrors when payload is invalid")
    void createEmployee_returns400WithFieldErrorsOnInvalidPayload() throws Exception {
        ObjectNode invalid = objectMapper.createObjectNode();
        invalid.put("firstName", "");
        invalid.put("lastName", "");
        invalid.put("email", "not-an-email");
        invalid.put("department", "");
        invalid.put("position", "");

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors").exists())
            .andExpect(jsonPath("$.fieldErrors.firstName").exists())
            .andExpect(jsonPath("$.fieldErrors.lastName").exists())
            .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    // ---------------------------------------------------------------------
    // GET /api/employees
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/employees returns 200 with the list of employees")
    void listEmployees_returns200WithList() throws Exception {
        persist("Alice", "Wong", "alice.wong@example.com", "Finance", "Analyst");
        persist("Carl", "Diaz", "carl.diaz@example.com", "IT", "DevOps Engineer");

        mockMvc.perform(get("/api/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].email").value("alice.wong@example.com"))
            .andExpect(jsonPath("$[1].email").value("carl.diaz@example.com"));
    }

    // ---------------------------------------------------------------------
    // GET /api/employees/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/employees/{id} returns 200 when employee exists")
    void getEmployeeById_returns200WhenFound() throws Exception {
        Employee saved = persist(
            "Jane", "Smith", "jane.smith@example.com", "HR", "HR Manager");

        mockMvc.perform(get("/api/employees/{id}", saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.firstName").value("Jane"))
            .andExpect(jsonPath("$.email").value("jane.smith@example.com"));
    }

    @Test
    @DisplayName("GET /api/employees/{id} returns 404 when employee does not exist")
    void getEmployeeById_returns404WhenNotFound() throws Exception {
        long missingId = 99999L;

        mockMvc.perform(get("/api/employees/{id}", missingId))
            .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------------
    // PUT /api/employees/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("PUT /api/employees/{id} returns 200 when employee is updated")
    void updateEmployee_returns200OnSuccess() throws Exception {
        Employee saved = persist(
            "Dora", "Lee", "dora.lee@example.com", "Legal", "Counsel");

        EmployeeRequest update = buildRequest(
            "Dora", "Lee-Updated", "dora.lee@example.com", "Legal", "Senior Counsel");

        mockMvc.perform(put("/api/employees/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.lastName").value("Lee-Updated"))
            .andExpect(jsonPath("$.position").value("Senior Counsel"));
    }

    @Test
    @DisplayName("PUT /api/employees/{id} returns 409 when new email is owned by another employee")
    void updateEmployee_returns409OnEmailConflict() throws Exception {
        persist("Eve", "Adams", "eve.adams@example.com", "Ops", "Ops Lead");
        Employee second = persist(
            "Frank", "Bell", "frank.bell@example.com", "Ops", "Ops Lead");

        EmployeeRequest update = buildRequest(
            "Frank", "Bell", "eve.adams@example.com", "Ops", "Ops Lead");

        mockMvc.perform(put("/api/employees/{id}", second.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isConflict());
    }

    // ---------------------------------------------------------------------
    // DELETE /api/employees/{id}
    // ---------------------------------------------------------------------

    @Test
    @DisplayName("DELETE /api/employees/{id} returns 204 then 404 on second call")
    void deleteEmployee_returns204Then404() throws Exception {
        Employee saved = persist(
            "Gail", "Stone", "gail.stone@example.com", "QA", "QA Engineer");

        mockMvc.perform(delete("/api/employees/{id}", saved.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/employees/{id}", saved.getId()))
            .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------------
    // Test helpers
    // ---------------------------------------------------------------------

    private Employee persist(String firstName, String lastName, String email,
                             String department, String position) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setDepartment(department);
        employee.setPosition(position);
        return employeeRepository.saveAndFlush(employee);
    }

    private EmployeeRequest buildRequest(String firstName, String lastName, String email,
                                         String department, String position) {
        EmployeeRequest request = new EmployeeRequest();
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setEmail(email);
        request.setDepartment(department);
        request.setPosition(position);
        return request;
    }
}
