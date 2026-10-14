package com.hirestack.controller;

import com.hirestack.dto.AuthResponse;
import com.hirestack.dto.LoginRequest;
import com.hirestack.dto.RegisterRequest;
import com.hirestack.entity.User;
import com.hirestack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for user registration, authentication, and token verification")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register new account", description = "Creates a new STUDENT or RECRUITER account and returns a signed JWT token.")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates user credentials using BCrypt and returns a 24-hour JWT token.")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Retrieves profile and role details for the currently authenticated JWT bearer.")
    public ResponseEntity<AuthResponse> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = authService.getProfile(authentication.getName());

        return ResponseEntity.ok(new AuthResponse(
                "Authenticated",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                null
        ));
    }
}