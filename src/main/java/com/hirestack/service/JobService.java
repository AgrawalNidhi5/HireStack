package com.hirestack.service;

import com.hirestack.dto.JobRequest;
import com.hirestack.entity.Job;
import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.JobRepository;
import com.hirestack.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobService(
            JobRepository jobRepository,
            UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Job createJob(JobRequest request, String recruiterEmail) {
        User recruiter = findRecruiter(recruiterEmail);

        Job job = new Job(
                request.getTitle(),
                request.getCompany(),
                request.getDescription(),
                request.getLocation(),
                request.getJobType(),
                request.getSkills(),
                request.getSalary()
        );

        if (request.getActive() != null) {
            job.setActive(request.getActive());
        }

        job.setRecruiter(recruiter);
        return jobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public List<Job> getAllJobs(String keyword, String location, String jobType) {
        if ((keyword == null || keyword.isBlank())
                && (location == null || location.isBlank())
                && (jobType == null || jobType.isBlank())) {
            return jobRepository.findByActiveTrueOrderByCreatedAtDesc();
        }

        String searchKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String searchLocation = (location != null && !location.isBlank()) ? location.trim() : null;
        String searchJobType = (jobType != null && !jobType.isBlank()) ? jobType.trim() : null;

        return jobRepository.searchJobs(searchKeyword, searchLocation, searchJobType);
    }

    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<Job> getAllJobsPaged(
            String keyword, String location, String jobType, org.springframework.data.domain.Pageable pageable) {

        if ((keyword == null || keyword.isBlank())
                && (location == null || location.isBlank())
                && (jobType == null || jobType.isBlank())) {
            return jobRepository.findByActiveTrueOrderByCreatedAtDesc(pageable);
        }

        String searchKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String searchLocation = (location != null && !location.isBlank()) ? location.trim() : null;
        String searchJobType = (jobType != null && !jobType.isBlank()) ? jobType.trim() : null;

        return jobRepository.searchJobsPaged(searchKeyword, searchLocation, searchJobType, pageable);
    }

    @Transactional(readOnly = true)
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Job> getJobsByRecruiter(String recruiterEmail) {
        User recruiter = findRecruiter(recruiterEmail);
        return jobRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiter.getId());
    }

    @Transactional
    public Job updateJob(Long jobId, JobRequest request, String recruiterEmail) {
        User recruiter = findRecruiter(recruiterEmail);
        Job job = getJobById(jobId);
        requireOwnership(recruiter, job);

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            job.setTitle(request.getTitle());
        }
        if (request.getCompany() != null && !request.getCompany().isBlank()) {
            job.setCompany(request.getCompany());
        }
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            job.setDescription(request.getDescription());
        }
        if (request.getLocation() != null && !request.getLocation().isBlank()) {
            job.setLocation(request.getLocation());
        }
        if (request.getJobType() != null && !request.getJobType().isBlank()) {
            job.setJobType(request.getJobType());
        }
        if (request.getSkills() != null && !request.getSkills().isBlank()) {
            job.setSkills(request.getSkills());
        }
        if (request.getSalary() != null) {
            job.setSalary(request.getSalary());
        }
        if (request.getActive() != null) {
            job.setActive(request.getActive());
        }

        return jobRepository.save(job);
    }

    @Transactional
    public Job toggleJobStatus(Long jobId, String recruiterEmail) {
        User recruiter = findRecruiter(recruiterEmail);
        Job job = getJobById(jobId);
        requireOwnership(recruiter, job);

        job.setActive(!job.isActive());
        return jobRepository.save(job);
    }

    @Transactional
    public void deleteJob(Long jobId, String recruiterEmail) {
        User recruiter = findRecruiter(recruiterEmail);
        Job job = getJobById(jobId);
        requireOwnership(recruiter, job);

        jobRepository.delete(job);
    }

    private User findRecruiter(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != Role.RECRUITER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only recruiters can perform this operation");
        }
        return user;
    }

    private void requireOwnership(User recruiter, Job job) {
        if (job.getRecruiter() == null || !job.getRecruiter().getId().equals(recruiter.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You are not authorized to modify another recruiter's job");
        }
    }
}
