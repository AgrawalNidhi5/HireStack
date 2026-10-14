package com.hirestack.controller;

import com.hirestack.dto.JobResponse;
import com.hirestack.dto.UserResponse;
import com.hirestack.entity.Role;
import com.hirestack.repository.ApplicationRepository;
import com.hirestack.repository.JobRepository;
import com.hirestack.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin Operations", description = "Privileged platform-wide management endpoints (Requires ROLE_ADMIN)")
public class AdminController {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminController(
            UserRepository userRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get platform metrics", description = "Retrieves total users, total active jobs, and total applications.")
    public ResponseEntity<Map<String, Object>> dashboard() {
        long totalUsers = userRepository.count();
        long totalJobs = jobRepository.count();
        long activeJobs = jobRepository.countByRecruiterIdAndActiveTrue(0L); // or count active
        long totalApplications = applicationRepository.count();

        long students = userRepository.findAll().stream().filter(u -> u.getRole() == Role.STUDENT).count();
        long recruiters = userRepository.findAll().stream().filter(u -> u.getRole() == Role.RECRUITER).count();
        long admins = userRepository.findAll().stream().filter(u -> u.getRole() == Role.ADMIN).count();

        return ResponseEntity.ok(Map.of(
                "role", "ADMIN",
                "message", "Welcome to Admin Dashboard",
                "totalUsers", totalUsers,
                "totalJobs", totalJobs,
                "totalApplications", totalApplications,
                "students", students,
                "recruiters", recruiters,
                "admins", admins
        ));
    }

    @GetMapping("/users")
    @Operation(summary = "List all platform users", description = "Returns all registered users with role and timestamp (passwords excluded).")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(UserResponse::new)
                .toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/jobs")
    @Operation(summary = "List all platform jobs", description = "Returns all jobs across all recruiters, both active and inactive.")
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        List<JobResponse> jobs = jobRepository.findAll().stream()
                .map(JobResponse::new)
                .toList();
        return ResponseEntity.ok(jobs);
    }
}