package com.hirestack.controller;

import com.hirestack.dto.JobResponse;
import com.hirestack.entity.Job;
import com.hirestack.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@Tag(name = "Public Job Discovery", description = "Public endpoints for exploring, searching, and viewing active job openings")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    @Operation(summary = "Search and list jobs", description = "Retrieves active job listings with optional keyword, location, and employment type filters.")
    public ResponseEntity<List<JobResponse>> getAllJobs(
            @Parameter(description = "Keyword matching title, company, or skills") @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by job location") @RequestParam(required = false) String location,
            @Parameter(description = "Filter by employment type (Full-Time, Internship, etc.)") @RequestParam(required = false) String jobType) {

        List<Job> jobs = jobService.getAllJobs(keyword, location, jobType);

        List<JobResponse> responses = jobs.stream()
                .map(JobResponse::new)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job details by ID", description = "Retrieves complete information for a specific job opening.")
    public ResponseEntity<JobResponse> getJobById(
            @Parameter(description = "Database ID of the job") @PathVariable Long id) {
        Job job = jobService.getJobById(id);
        return ResponseEntity.ok(new JobResponse(job));
    }
}
