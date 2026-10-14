package com.hirestack.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String jobType;

    @Column(nullable = false)
    private String skills;

    @Column
    private String salary;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruiter_id")
    private User recruiter;

    public Job() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public Job(String title, String company, String description,
               String location, String jobType, String skills) {
        this.title = title;
        this.company = company;
        this.description = description;
        this.location = location;
        this.jobType = jobType;
        this.skills = skills;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public Job(String title, String company, String description,
               String location, String jobType, String skills, String salary) {
        this.title = title;
        this.company = company;
        this.description = description;
        this.location = location;
        this.jobType = jobType;
        this.skills = skills;
        this.salary = salary;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getJobType() { return jobType; }
    public String getSkills() { return skills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public User getRecruiter() { return recruiter; }
    public String getSalary() { return salary; }
    public boolean isActive() { return active; }

    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setCompany(String company) { this.company = company; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public void setSkills(String skills) { this.skills = skills; }
    public void setSalary(String salary) { this.salary = salary; }
    public void setActive(boolean active) { this.active = active; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setRecruiter(User recruiter) { this.recruiter = recruiter; }
}
