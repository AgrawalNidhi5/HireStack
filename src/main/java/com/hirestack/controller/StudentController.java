package com.hirestack.controller;

import com.hirestack.dto.StudentDashboardResponse;
import com.hirestack.service.ApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final ApplicationService applicationService;

    public StudentController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<StudentDashboardResponse> dashboard(Authentication authentication) {
        return ResponseEntity.ok(
                applicationService.getStudentDashboard(authentication.getName())
        );
    }
}