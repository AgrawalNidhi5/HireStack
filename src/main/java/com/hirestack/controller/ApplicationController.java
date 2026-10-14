package com.hirestack.controller;

import com.hirestack.dto.ApplicationResponse;
import com.hirestack.dto.ApplicationStatusRequest;
import com.hirestack.entity.Application;
import com.hirestack.entity.ApplicationStatus;
import com.hirestack.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    private ApplicationResponse toResponse(Application app) {
        return applicationService.toApplicationResponse(app);
    }

    @PostMapping("/jobs/{jobId}")
    public ResponseEntity<ApplicationResponse> applyForJob(
            @PathVariable Long jobId,
            Authentication authentication) {

        Application app = applicationService.applyForJob(
                authentication.getName(), jobId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(app));
    }

    @GetMapping("/my")
    public List<ApplicationResponse> getMyApplications(
            Authentication authentication) {
        return applicationService
                .getMyApplications(authentication.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/jobs/{jobId}/applicants")
    public List<ApplicationResponse> getApplicants(
            @PathVariable Long jobId,
            Authentication authentication) {
        return applicationService
                .getApplicantsForJob(authentication.getName(), jobId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/recruiter")
    public List<ApplicationResponse> getAllRecruiterApplications(
            Authentication authentication) {
        return applicationService
                .getAllApplicantsForRecruiter(authentication.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PatchMapping("/{applicationId}/status")
    public Map<String, String> updateStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusRequest request,
            Authentication authentication) {

        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Status is required");
        }

        ApplicationStatus status;
        try {
            status = ApplicationStatus.valueOf(
                    request.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid application status. Allowed: APPLIED, SHORTLISTED, INTERVIEW, SELECTED, REJECTED");
        }

        applicationService.updateApplicationStatus(
                authentication.getName(), applicationId, status);

        return Map.of(
                "message", "Application status updated successfully",
                "status", status.name()
        );
    }
}
