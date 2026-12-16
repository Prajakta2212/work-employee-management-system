
package com.workemployee.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String uniqueEmail() {
        return "test_" + UUID.randomUUID() + "@example.com";
    }

    // Helper: Register user and get JWT token
    private String registerAndGetToken() throws Exception {

        String email = uniqueEmail();

        String registerRequest = """
                {
                    "name": "Test User",
                    "email": "%s",
                    "password": "Test@123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerRequest))
                .andExpect(status().is2xxSuccessful());

        String loginRequest = """
                {
                    "email": "%s",
                    "password": "Test@123"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        Pattern pattern = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(response);

        if (!matcher.find()) {
            throw new AssertionError("JWT token not found: " + response);
        }

        return matcher.group(1);
    }

    // 1. Register user
    @Test
    void registerUser_shouldReturnSuccess() throws Exception {

        String email = uniqueEmail();

        String request = """
                {
                    "name": "Test User",
                    "email": "%s",
                    "password": "Test@123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().is2xxSuccessful());
    }

    // 2. Login with valid credentials
    @Test
    void loginUser_shouldReturnJwtToken() throws Exception {

        String email = uniqueEmail();

        String registerRequest = """
                {
                    "name": "Test User",
                    "email": "%s",
                    "password": "Test@123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerRequest))
                .andExpect(status().is2xxSuccessful());

        String loginRequest = """
                {
                    "email": "%s",
                    "password": "Test@123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    // 3. Login with incorrect password
    @Test
    void loginWithWrongPassword_shouldReturnUnauthorized() throws Exception {

        String email = uniqueEmail();

        String registerRequest = """
                {
                    "name": "Test User",
                    "email": "%s",
                    "password": "Test@123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerRequest))
                .andExpect(status().is2xxSuccessful());

        String loginRequest = """
                {
                    "email": "%s",
                    "password": "WrongPassword"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isUnauthorized());
    }

    // 4. Access employees without JWT
    @Test
    void accessEmployeesWithoutToken_shouldReturn401() throws Exception {

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized());
    }

    // 5. Access employees with valid JWT
    @Test
    void accessEmployeesWithValidToken_shouldReturn200() throws Exception {

        String token = registerAndGetToken();

        mockMvc.perform(get("/api/employees")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    // 6. Access employees with invalid JWT
    @Test
    void accessEmployeesWithInvalidToken_shouldReturn401() throws Exception {

        mockMvc.perform(get("/api/employees")
                .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }
}
