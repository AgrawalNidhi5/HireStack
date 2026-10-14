package com.hirestack.controller;

import com.hirestack.dto.ApplicationResponse;
import com.hirestack.dto.ApplicationStatusRequest;
import com.hirestack.entity.Application;
import com.hirestack.entity.ApplicationStatus;
import com.hirestack.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Applications & Candidate Pipeline", description = "Endpoints for job application submissions, tracking, and status progression")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    private ApplicationResponse toResponse(Application app) {
        return applicationService.toApplicationResponse(app);
    }

    @PostMapping("/jobs/{jobId}")
    @Operation(summary = "Submit job application", description = "Submits a student's application to a job. Enforces duplicate prevention (409 Conflict) and active job check (400 Bad Request).")
    public ResponseEntity<ApplicationResponse> applyForJob(
            @PathVariable Long jobId,
            Authentication authentication) {

        Application app = applicationService.applyForJob(
                authentication.getName(), jobId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(app));
    }

    @GetMapping("/my")
    @Operation(summary = "Get candidate applications", description = "Retrieves all applications submitted by the currently authenticated student.")
    public List<ApplicationResponse> getMyApplications(
            Authentication authentication) {
        return applicationService
                .getMyApplications(authentication.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/jobs/{jobId}/applicants")
    @Operation(summary = "Get applicants for specific job", description = "Retrieves candidates for a job owned by the calling recruiter.")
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
    @Operation(summary = "Get all applicants for recruiter", description = "Retrieves all candidate applications across all jobs owned by the authenticated recruiter.")
    public List<ApplicationResponse> getAllRecruiterApplications(
            Authentication authentication) {
        return applicationService
                .getAllApplicantsForRecruiter(authentication.getName())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PatchMapping("/{applicationId}/status")
    @Operation(summary = "Update candidate pipeline stage", description = "Advances or updates candidate application status: APPLIED, SHORTLISTED, INTERVIEW, SELECTED, or REJECTED.")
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
