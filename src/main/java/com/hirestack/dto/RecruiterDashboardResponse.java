package com.hirestack.dto;

import java.util.List;
import java.util.Map;

public class RecruiterDashboardResponse {

    private String name;
    private String email;
    private long totalJobsPosted;
    private long activeJobs;
    private long totalApplicants;
    private Map<String, Long> applicationsByStatus;
    private List<ApplicationResponse> recentApplications;
    private List<JobResponse> recentJobs;

    public RecruiterDashboardResponse() {
    }

    public RecruiterDashboardResponse(
            String name,
            String email,
            long totalJobsPosted,
            long activeJobs,
            long totalApplicants,
            Map<String, Long> applicationsByStatus,
            List<ApplicationResponse> recentApplications,
            List<JobResponse> recentJobs) {
        this.name = name;
        this.email = email;
        this.totalJobsPosted = totalJobsPosted;
        this.activeJobs = activeJobs;
        this.totalApplicants = totalApplicants;
        this.applicationsByStatus = applicationsByStatus;
        this.recentApplications = recentApplications;
        this.recentJobs = recentJobs;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public long getTotalJobsPosted() { return totalJobsPosted; }
    public void setTotalJobsPosted(long totalJobsPosted) { this.totalJobsPosted = totalJobsPosted; }

    public long getActiveJobs() { return activeJobs; }
    public void setActive(long activeJobs) { this.activeJobs = activeJobs; }

    public long getTotalApplicants() { return totalApplicants; }
    public void setTotalApplicants(long totalApplicants) { this.totalApplicants = totalApplicants; }

    public Map<String, Long> getApplicationsByStatus() { return applicationsByStatus; }
    public void setApplicationsByStatus(Map<String, Long> applicationsByStatus) { this.applicationsByStatus = applicationsByStatus; }

    public List<ApplicationResponse> getRecentApplications() { return recentApplications; }
    public void setRecentApplications(List<ApplicationResponse> recentApplications) { this.recentApplications = recentApplications; }

    public List<JobResponse> getRecentJobs() { return recentJobs; }
    public void setRecentJobs(List<JobResponse> recentJobs) { this.recentJobs = recentJobs; }
}
