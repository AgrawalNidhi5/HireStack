package com.hirestack.controller;

import com.hirestack.dto.StudentDashboardResponse;
import com.hirestack.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@Tag(name = "Student Operations", description = "Endpoints for student dashboard and candidate tracking (Requires ROLE_STUDENT)")
public class StudentController {

    private final ApplicationService applicationService;

    public StudentController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get student dashboard metrics", description = "Returns candidate statistics across all application stages and top 5 recent submissions.")
    public ResponseEntity<StudentDashboardResponse> dashboard(Authentication authentication) {
        return ResponseEntity.ok(
                applicationService.getStudentDashboard(authentication.getName())
        );
    }
}