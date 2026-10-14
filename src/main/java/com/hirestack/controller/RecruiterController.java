package com.hirestack.controller;

import com.hirestack.dto.ApplicationResponse;
import com.hirestack.dto.JobRequest;
import com.hirestack.dto.JobResponse;
import com.hirestack.dto.RecruiterDashboardResponse;
import com.hirestack.entity.Job;
import com.hirestack.service.ApplicationService;
import com.hirestack.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recruiter")
@Tag(name = "Recruiter Operations", description = "Endpoints for job postings, status toggling, and applicant review (Requires ROLE_RECRUITER)")
public class RecruiterController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    public RecruiterController(JobService jobService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get recruiter dashboard metrics", description = "Retrieves live statistics: total jobs, active jobs, applicant counts, and pipeline status breakdown.")
    public ResponseEntity<RecruiterDashboardResponse> dashboard(Authentication authentication) {
        return ResponseEntity.ok(
                applicationService.getRecruiterDashboard(authentication.getName())
        );
    }

    @PostMapping("/jobs")
    @Operation(summary = "Publish new job opening", description = "Creates a new job listing associated with the authenticated recruiter.")
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody JobRequest request,
            Authentication authentication) {

        Job job = jobService.createJob(
                request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(new JobResponse(job));
    }

    @GetMapping("/jobs")
    @Operation(summary = "List recruiter's jobs", description = "Returns all jobs posted by the authenticated recruiter.")
    public ResponseEntity<List<JobResponse>> getMyJobs(Authentication authentication) {
        List<JobResponse> jobs = jobService.getJobsByRecruiter(authentication.getName())
                .stream()
                .map(JobResponse::new)
                .toList();

        return ResponseEntity.ok(jobs);
    }

    @PutMapping("/jobs/{id}")
    @Operation(summary = "Update job details", description = "Updates job requirements. Enforces recruiter ownership check.")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request,
            Authentication authentication) {

        Job updatedJob = jobService.updateJob(id, request, authentication.getName());
        return ResponseEntity.ok(new JobResponse(updatedJob));
    }

    @PatchMapping("/jobs/{id}/toggle-status")
    @Operation(summary = "Toggle job active status", description = "Switches job status between Active and Closed.")
    public ResponseEntity<JobResponse> toggleJobStatus(
            @PathVariable Long id,
            Authentication authentication) {

        Job toggled = jobService.toggleJobStatus(id, authentication.getName());
        return ResponseEntity.ok(new JobResponse(toggled));
    }

    @DeleteMapping("/jobs/{id}")
    @Operation(summary = "Delete job listing", description = "Permanently deletes job requisition. Enforces recruiter ownership.")
    public ResponseEntity<Map<String, String>> deleteJob(
            @PathVariable Long id,
            Authentication authentication) {

        jobService.deleteJob(id, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Job deleted successfully", "id", id.toString()));
    }

    @GetMapping("/jobs/{id}/applicants")
    @Operation(summary = "Get applicants for job", description = "Retrieves candidate applications for a specific job owned by the recruiter.")
    public ResponseEntity<List<ApplicationResponse>> getJobApplicants(
            @PathVariable Long id,
            Authentication authentication) {

        List<ApplicationResponse> applicants = applicationService
                .getApplicantsForJob(authentication.getName(), id)
                .stream()
                .map(applicationService::toApplicationResponse)
                .toList();

        return ResponseEntity.ok(applicants);
    }
}
