package com.hirestack.controller;

import com.hirestack.dto.ApplicationResponse;
import com.hirestack.dto.JobRequest;
import com.hirestack.dto.JobResponse;
import com.hirestack.dto.RecruiterDashboardResponse;
import com.hirestack.entity.Job;
import com.hirestack.service.ApplicationService;
import com.hirestack.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recruiter")
public class RecruiterController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    public RecruiterController(JobService jobService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<RecruiterDashboardResponse> dashboard(Authentication authentication) {
        return ResponseEntity.ok(
                applicationService.getRecruiterDashboard(authentication.getName())
        );
    }

    @PostMapping("/jobs")
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody JobRequest request,
            Authentication authentication) {

        Job job = jobService.createJob(
                request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(new JobResponse(job));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponse>> getMyJobs(Authentication authentication) {
        List<JobResponse> jobs = jobService.getJobsByRecruiter(authentication.getName())
                .stream()
                .map(JobResponse::new)
                .toList();

        return ResponseEntity.ok(jobs);
    }

    @PutMapping("/jobs/{id}")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request,
            Authentication authentication) {

        Job updatedJob = jobService.updateJob(id, request, authentication.getName());
        return ResponseEntity.ok(new JobResponse(updatedJob));
    }

    @PatchMapping("/jobs/{id}/toggle-status")
    public ResponseEntity<JobResponse> toggleJobStatus(
            @PathVariable Long id,
            Authentication authentication) {

        Job toggled = jobService.toggleJobStatus(id, authentication.getName());
        return ResponseEntity.ok(new JobResponse(toggled));
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<Map<String, String>> deleteJob(
            @PathVariable Long id,
            Authentication authentication) {

        jobService.deleteJob(id, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Job deleted successfully", "id", id.toString()));
    }

    @GetMapping("/jobs/{id}/applicants")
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
