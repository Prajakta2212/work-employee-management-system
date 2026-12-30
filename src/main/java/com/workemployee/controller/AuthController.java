
package com.workemployee.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.workemployee.dto.LoginRequest;
import com.workemployee.dto.LoginResponse;
import com.workemployee.dto.RegisterRequest;
import com.workemployee.dto.RegisterResponse;
import com.workemployee.entity.User;
import com.workemployee.service.JwtService;
import com.workemployee.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // Register a new user
    @PostMapping("/register")
    public RegisterResponse registerUser(
            @RequestBody RegisterRequest request) {

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        // Every new registration gets USER role
        user.setRole("ADMIN");

        try {
            User savedUser = userService.registerUser(user);

            return new RegisterResponse(
                    "User registered successfully",
                    savedUser.getEmail(),
                    savedUser.getRole()
            );

        } catch (RuntimeException ex) {
            if ("Email already registered".equals(ex.getMessage())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already registered"
                );
            }
            throw ex;
        }
    }

    // Login and generate JWT token
    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody LoginRequest request) {

        try {
            User user = userService.loginUser(
                    request.getEmail(),
                    request.getPassword()
            );

            String token = jwtService.generateToken(user);

            return new LoginResponse(
                    token,
                    user.getEmail(),
                    user.getRole()
            );

        } catch (RuntimeException ex) {
            if ("Invalid email or password".equals(ex.getMessage())) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                );
            }
            throw ex;
        }
    }
}
