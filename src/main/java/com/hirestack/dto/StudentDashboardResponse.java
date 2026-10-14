package com.hirestack.dto;

import java.util.List;

public class StudentDashboardResponse {

    private String name;
    private String email;
    private long totalApplications;
    private long pendingApplications;
    private long shortlistedApplications;
    private long interviewApplications;
    private long selectedApplications;
    private long rejectedApplications;
    private List<ApplicationResponse> recentApplications;
    private List<JobResponse> recentJobs;

    public StudentDashboardResponse() {
    }

    public StudentDashboardResponse(
            String name,
            String email,
            long totalApplications,
            long pendingApplications,
            long shortlistedApplications,
            long interviewApplications,
            long selectedApplications,
            long rejectedApplications,
            List<ApplicationResponse> recentApplications,
            List<JobResponse> recentJobs) {
        this.name = name;
        this.email = email;
        this.totalApplications = totalApplications;
        this.pendingApplications = pendingApplications;
        this.shortlistedApplications = shortlistedApplications;
        this.interviewApplications = interviewApplications;
        this.selectedApplications = selectedApplications;
        this.rejectedApplications = rejectedApplications;
        this.recentApplications = recentApplications;
        this.recentJobs = recentJobs;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public long getPendingApplications() { return pendingApplications; }
    public void setPendingApplications(long pendingApplications) { this.pendingApplications = pendingApplications; }

    public long getShortlistedApplications() { return shortlistedApplications; }
    public void setShortlistedApplications(long shortlistedApplications) { this.shortlistedApplications = shortlistedApplications; }

    public long getInterviewApplications() { return interviewApplications; }
    public void setInterviewApplications(long interviewApplications) { this.interviewApplications = interviewApplications; }

    public long getSelectedApplications() { return selectedApplications; }
    public void setSelectedApplications(long selectedApplications) { this.selectedApplications = selectedApplications; }

    public long getRejectedApplications() { return rejectedApplications; }
    public void setRejectedApplications(long rejectedApplications) { this.rejectedApplications = rejectedApplications; }

    public List<ApplicationResponse> getRecentApplications() { return recentApplications; }
    public void setRecentApplications(List<ApplicationResponse> recentApplications) { this.recentApplications = recentApplications; }

    public List<JobResponse> getRecentJobs() { return recentJobs; }
    public void setRecentJobs(List<JobResponse> recentJobs) { this.recentJobs = recentJobs; }
}
