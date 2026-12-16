
package com.workemployee.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    private String employeeJson() {
        return """
                {
                    "firstName": "Prajakta",
                    "lastName": "Narayankar",
                    "email": "test_%s@example.com",
                    "department": "IT",
                    "salary": 60000.0
                }
                """.formatted(UUID.randomUUID());
    }

    private long createEmployee() throws Exception {

        MvcResult result = mockMvc.perform(post("/api/employees")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                        .user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson()))
                .andExpect(status().is2xxSuccessful())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        Pattern pattern = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(response);

        if (!matcher.find()) {
            throw new AssertionError("Employee ID not found: " + response);
        }

        return Long.parseLong(matcher.group(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllEmployees_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployee_shouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson()))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("Prajakta"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getEmployeeById_shouldReturn200() throws Exception {
        long id = createEmployee();

        mockMvc.perform(get("/api/employees/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateEmployee_shouldReturnSuccess() throws Exception {
        long id = createEmployee();

        String updatedJson = """
                {
                    "firstName": "Updated",
                    "lastName": "Employee",
                    "email": "updated@example.com",
                    "department": "HR",
                    "salary": 70000.0
                }
                """;

        mockMvc.perform(put("/api/employees/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedJson))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.firstName").value("Updated"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteEmployee_shouldReturnSuccess() throws Exception {
        long id = createEmployee();

        mockMvc.perform(delete("/api/employees/" + id))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void searchEmployees_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/employees/search")
                .param("department", "IT"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void pagination_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/employees/page")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void sorting_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/employees/sort")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "salary")
                .param("direction", "desc"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void filtering_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/employees/filter")
                .param("department", "IT")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "id")
                .param("direction", "asc"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployeeWithInvalidData_shouldReturn400() throws Exception {
        String invalidJson = """
                {
                    "firstName": "",
                    "lastName": "",
                    "email": "invalid-email",
                    "department": "",
                    "salary": -100
                }
                """;

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotCreateEmployee_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    void getEmployeesWithoutAuthentication_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized());
    }
}
