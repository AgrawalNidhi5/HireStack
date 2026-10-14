package com.hirestack.controller;

import com.hirestack.dto.UserResponse;
import com.hirestack.entity.User;
import com.hirestack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Profile & Identity", description = "Endpoints for retrieving authenticated user identity and profile metadata")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated email", description = "Returns the email from the active JWT security context.")
    public Map<String, String> getCurrentUser(Authentication authentication) {
        return Map.of(
                "email", authentication.getName(),
                "message", "You are authenticated!"
        );
    }

    @GetMapping("/profile")
    @Operation(summary = "Get full user profile", description = "Returns full profile details including user ID, name, email, role, and registration date.")
    public ResponseEntity<UserResponse> getProfile(Authentication authentication) {
        User user = authService.getProfile(authentication.getName());
        return ResponseEntity.ok(new UserResponse(user));
    }
}