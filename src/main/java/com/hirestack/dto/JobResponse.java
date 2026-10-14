package com.hirestack.dto;

import com.hirestack.entity.Job;

import java.time.LocalDateTime;

public class JobResponse {

    private Long id;
    private String title;
    private String company;
    private String description;
    private String location;
    private String jobType;
    private String skills;
    private String salary;
    private boolean active;
    private LocalDateTime createdAt;
    private Long recruiterId;
    private String recruiterName;
    private String recruiterEmail;

    public JobResponse() {
    }

    public JobResponse(Job job) {
        this.id = job.getId();
        this.title = job.getTitle();
        this.company = job.getCompany();
        this.description = job.getDescription();
        this.location = job.getLocation();
        this.jobType = job.getJobType();
        this.skills = job.getSkills();
        this.salary = job.getSalary();
        this.active = job.isActive();
        this.createdAt = job.getCreatedAt();
        if (job.getRecruiter() != null) {
            this.recruiterId = job.getRecruiter().getId();
            this.recruiterName = job.getRecruiter().getName();
            this.recruiterEmail = job.getRecruiter().getEmail();
        }
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getJobType() { return jobType; }
    public String getSkills() { return skills; }
    public String getSalary() { return salary; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Long getRecruiterId() { return recruiterId; }
    public String getRecruiterName() { return recruiterName; }
    public String getRecruiterEmail() { return recruiterEmail; }
}
