package com.hirestack.service;

import com.hirestack.dto.ApplicationResponse;
import com.hirestack.dto.JobResponse;
import com.hirestack.dto.RecruiterDashboardResponse;
import com.hirestack.dto.StudentDashboardResponse;
import com.hirestack.entity.Application;
import com.hirestack.entity.ApplicationStatus;
import com.hirestack.entity.Job;
import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.ApplicationRepository;
import com.hirestack.repository.JobRepository;
import com.hirestack.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApplicationService {

    private static final Logger logger =
            LoggerFactory.getLogger(ApplicationService.class);

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository,
            UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    public ApplicationResponse toApplicationResponse(Application app) {
        return new ApplicationResponse(
                app.getId(),
                app.getStudent().getId(),
                app.getStudent().getName(),
                app.getStudent().getEmail(),
                app.getJob().getId(),
                app.getJob().getTitle(),
                app.getJob().getCompany(),
                app.getStatus().name(),
                app.getAppliedAt()
        );
    }

    @Transactional
    public Application applyForJob(String email, Long jobId) {
        User student = findUser(email);

        logger.info("Apply request: email={}, role={}, jobId={}",
                email, student.getRole(), jobId);

        if (student.getRole() != Role.STUDENT) {
            logger.warn("Application denied: user is not a student");
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only students can apply for jobs");
        }

        Job job = findJob(jobId);

        if (!job.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This job is no longer active");
        }

        boolean alreadyApplied =
                applicationRepository.existsByStudentIdAndJobId(
                        student.getId(), jobId);

        logger.info(
                "Duplicate check: studentId={}, jobId={}, alreadyApplied={}",
                student.getId(), jobId, alreadyApplied);

        if (alreadyApplied) {
            logger.warn(
                    "Duplicate application rejected: studentId={}, jobId={}",
                    student.getId(), jobId);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied for this job");
        }

        try {
            return applicationRepository.save(new Application(student, job));
        } catch (DataIntegrityViolationException ex) {
            logger.warn("Database unique constraint caught race-condition duplicate application", ex);
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied for this job");
        }
    }

    @Transactional(readOnly = true)
    public List<Application> getMyApplications(String email) {
        User student = findUser(email);

        if (student.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only students can view their applications");
        }

        return applicationRepository
                .findByStudentIdOrderByAppliedAtDesc(student.getId());
    }

    @Transactional(readOnly = true)
    public List<Application> getApplicantsForJob(
            String recruiterEmail, Long jobId) {

        User recruiter = findUser(recruiterEmail);
        requireRecruiter(recruiter);

        Job job = findJob(jobId);
        requireOwnership(recruiter, job);

        return applicationRepository
                .findByJobIdOrderByAppliedAtDesc(jobId);
    }

    @Transactional(readOnly = true)
    public List<Application> getAllApplicantsForRecruiter(String recruiterEmail) {
        User recruiter = findUser(recruiterEmail);
        requireRecruiter(recruiter);

        return applicationRepository.findByRecruiterId(recruiter.getId());
    }

    @Transactional
    public Application updateApplicationStatus(
            String recruiterEmail,
            Long applicationId,
            ApplicationStatus newStatus) {

        User recruiter = findUser(recruiterEmail);
        requireRecruiter(recruiter);

        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Application not found"));

        requireOwnership(recruiter, application.getJob());

        ApplicationStatus current = application.getStatus();

        if (current == ApplicationStatus.REJECTED
                || current == ApplicationStatus.SELECTED) {
            if (newStatus == current) {
                return application;
            }
        }

        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard(String studentEmail) {
        User student = findUser(studentEmail);
        if (student.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only students can access student dashboard");
        }

        long total = applicationRepository.countByStudentId(student.getId());
        long pending = applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.APPLIED);
        long shortlisted = applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.SHORTLISTED);
        long interview = applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.INTERVIEW);
        long selected = applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.SELECTED);
        long rejected = applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.REJECTED);

        List<ApplicationResponse> recentApps = applicationRepository
                .findTop5ByStudentIdOrderByAppliedAtDesc(student.getId())
                .stream()
                .map(this::toApplicationResponse)
                .toList();

        List<JobResponse> recentJobs = jobRepository
                .findTop5ByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(JobResponse::new)
                .toList();

        return new StudentDashboardResponse(
                student.getName(),
                student.getEmail(),
                total,
                pending,
                shortlisted,
                interview,
                selected,
                rejected,
                recentApps,
                recentJobs
        );
    }

    @Transactional(readOnly = true)
    public RecruiterDashboardResponse getRecruiterDashboard(String recruiterEmail) {
        User recruiter = findUser(recruiterEmail);
        requireRecruiter(recruiter);

        long totalJobs = jobRepository.countByRecruiterId(recruiter.getId());
        long activeJobs = jobRepository.countByRecruiterIdAndActiveTrue(recruiter.getId());
        long totalApplicants = applicationRepository.countByRecruiterId(recruiter.getId());

        List<Object[]> statusCounts = applicationRepository.countByStatusForRecruiter(recruiter.getId());
        Map<String, Long> statusMap = new HashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            statusMap.put(status.name(), 0L);
        }
        for (Object[] row : statusCounts) {
            ApplicationStatus st = (ApplicationStatus) row[0];
            Long cnt = ((Number) row[1]).longValue();
            statusMap.put(st.name(), cnt);
        }

        List<ApplicationResponse> recentApps = applicationRepository
                .findTop5ByJobRecruiterIdOrderByAppliedAtDesc(recruiter.getId())
                .stream()
                .map(this::toApplicationResponse)
                .toList();

        List<JobResponse> recentJobs = jobRepository
                .findTop5ByRecruiterIdOrderByCreatedAtDesc(recruiter.getId())
                .stream()
                .map(JobResponse::new)
                .toList();

        return new RecruiterDashboardResponse(
                recruiter.getName(),
                recruiter.getEmail(),
                totalJobs,
                activeJobs,
                totalApplicants,
                statusMap,
                recentApps,
                recentJobs
        );
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private Job findJob(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found"));
    }

    private void requireRecruiter(User user) {
        if (user.getRole() != Role.RECRUITER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only recruiters can perform this operation");
        }
    }

    private void requireOwnership(User recruiter, Job job) {
        if (job.getRecruiter() == null
                || !job.getRecruiter().getId().equals(recruiter.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only manage applications for your own jobs");
        }
    }
}
