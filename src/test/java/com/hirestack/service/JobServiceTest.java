package com.hirestack.service;

import com.hirestack.dto.JobRequest;
import com.hirestack.entity.Job;
import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.JobRepository;
import com.hirestack.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JobService Unit Tests")
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobService jobService;

    private User recruiter1;
    private User recruiter2;
    private User studentUser;
    private Job sampleJob;

    @BeforeEach
    void setUp() {
        recruiter1 = new User("Recruiter Alpha", "recruiter1@hirestack.com", "pass123", Role.RECRUITER);
        recruiter1.setId(101L);

        recruiter2 = new User("Recruiter Beta", "recruiter2@hirestack.com", "pass123", Role.RECRUITER);
        recruiter2.setId(102L);

        studentUser = new User("Student Charlie", "charlie@test.com", "pass123", Role.STUDENT);
        studentUser.setId(201L);

        sampleJob = new Job(
                "Java Backend Engineer",
                "Google",
                "Design scalable distributed microservices.",
                "Bangalore, India",
                "Full-time",
                "Java, Spring Boot, MySQL",
                "18-25 LPA"
        );
        sampleJob.setId(501L);
        sampleJob.setActive(true);
        sampleJob.setRecruiter(recruiter1);
    }

    @Test
    @DisplayName("createJob() - Successfully creates a job when requested by an authorized RECRUITER")
    void createJob_Success() {
        JobRequest request = new JobRequest(
                "Cloud Architect",
                "AWS",
                "Cloud infrastructure development",
                "Remote",
                "Full-time",
                "AWS, Terraform, Go",
                "25-35 LPA"
        );

        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));
        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> {
            Job saved = invocation.getArgument(0);
            saved.setId(502L);
            return saved;
        });

        Job created = jobService.createJob(request, "recruiter1@hirestack.com");

        assertNotNull(created);
        assertEquals("Cloud Architect", created.getTitle());
        assertEquals("AWS", created.getCompany());
        assertEquals(recruiter1, created.getRecruiter());
        assertTrue(created.isActive());

        verify(jobRepository, times(1)).save(any(Job.class));
    }

    @Test
    @DisplayName("createJob() - Throws 403 FORBIDDEN when caller is a STUDENT")
    void createJob_ThrowsForbidden_WhenCallerIsStudent() {
        JobRequest request = new JobRequest("Title", "Company", "Desc", "Loc", "Full", "Skills", "Salary");

        when(userRepository.findByEmail("charlie@test.com")).thenReturn(Optional.of(studentUser));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                jobService.createJob(request, "charlie@test.com"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertTrue(ex.getReason().contains("Only recruiters can perform this operation"));
        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    @DisplayName("createJob() - Throws 404 NOT FOUND when caller email does not exist")
    void createJob_ThrowsNotFound_WhenCallerNotFound() {
        JobRequest request = new JobRequest("Title", "Company", "Desc", "Loc", "Full", "Skills", "Salary");

        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                jobService.createJob(request, "unknown@test.com"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("getAllJobs() - Calls findByActiveTrueOrderByCreatedAtDesc() when no search filters are provided")
    void getAllJobs_ReturnsAllActiveJobs_WhenNoFilters() {
        when(jobRepository.findByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of(sampleJob));

        List<Job> results = jobService.getAllJobs(null, null, "");

        assertEquals(1, results.size());
        assertEquals("Java Backend Engineer", results.get(0).getTitle());
        verify(jobRepository, times(1)).findByActiveTrueOrderByCreatedAtDesc();
        verify(jobRepository, never()).searchJobs(any(), any(), any());
    }

    @Test
    @DisplayName("getAllJobs() - Calls searchJobs() when filters are provided")
    void getAllJobs_DelegatesToSearch_WhenFiltersProvided() {
        when(jobRepository.searchJobs("Java", "Bangalore", "Full-time"))
                .thenReturn(List.of(sampleJob));

        List<Job> results = jobService.getAllJobs(" Java ", " Bangalore ", "Full-time");

        assertEquals(1, results.size());
        verify(jobRepository, times(1)).searchJobs("Java", "Bangalore", "Full-time");
    }

    @Test
    @DisplayName("getJobById() - Returns Job when found")
    void getJobById_Success() {
        when(jobRepository.findById(501L)).thenReturn(Optional.of(sampleJob));

        Job job = jobService.getJobById(501L);

        assertNotNull(job);
        assertEquals(501L, job.getId());
        assertEquals("Java Backend Engineer", job.getTitle());
    }

    @Test
    @DisplayName("getJobById() - Throws 404 NOT FOUND when job ID does not exist")
    void getJobById_ThrowsNotFound() {
        when(jobRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                jobService.getJobById(999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertTrue(ex.getReason().contains("Job not found with id: 999"));
    }

    @Test
    @DisplayName("updateJob() - Successfully updates job fields when caller is the job owner")
    void updateJob_Success_WhenOwner() {
        JobRequest updateReq = new JobRequest(
                "Lead Java Backend Engineer",
                "Alphabet Inc",
                "Leading architectural design",
                "Remote",
                "Full-time",
                "Java 17, Spring Cloud, Kafka",
                "30-40 LPA"
        );

        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));
        when(jobRepository.findById(501L)).thenReturn(Optional.of(sampleJob));
        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Job updated = jobService.updateJob(501L, updateReq, "recruiter1@hirestack.com");

        assertNotNull(updated);
        assertEquals("Lead Java Backend Engineer", updated.getTitle());
        assertEquals("Alphabet Inc", updated.getCompany());
        assertEquals("30-40 LPA", updated.getSalary());

        verify(jobRepository, times(1)).save(sampleJob);
    }

    @Test
    @DisplayName("updateJob() - Throws 403 FORBIDDEN when another recruiter attempts to modify the job")
    void updateJob_ThrowsForbidden_WhenRivalRecruiter() {
        JobRequest updateReq = new JobRequest("Tampered Title", null, null, null, null, null, null);

        when(userRepository.findByEmail("recruiter2@hirestack.com")).thenReturn(Optional.of(recruiter2));
        when(jobRepository.findById(501L)).thenReturn(Optional.of(sampleJob));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                jobService.updateJob(501L, updateReq, "recruiter2@hirestack.com"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertTrue(ex.getReason().contains("not authorized to modify another recruiter's job"));
        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    @DisplayName("toggleJobStatus() - Inverts job active status when caller is the owner")
    void toggleJobStatus_Success() {
        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));
        when(jobRepository.findById(501L)).thenReturn(Optional.of(sampleJob));
        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertTrue(sampleJob.isActive());

        Job toggled = jobService.toggleJobStatus(501L, "recruiter1@hirestack.com");

        assertFalse(toggled.isActive());
        verify(jobRepository, times(1)).save(sampleJob);
    }

    @Test
    @DisplayName("deleteJob() - Deletes job when caller is the owner")
    void deleteJob_Success() {
        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));
        when(jobRepository.findById(501L)).thenReturn(Optional.of(sampleJob));

        jobService.deleteJob(501L, "recruiter1@hirestack.com");

        verify(jobRepository, times(1)).delete(sampleJob);
    }

    @Test
    @DisplayName("deleteJob() - Throws 403 FORBIDDEN when non-owner tries to delete")
    void deleteJob_ThrowsForbidden_WhenNonOwner() {
        when(userRepository.findByEmail("recruiter2@hirestack.com")).thenReturn(Optional.of(recruiter2));
        when(jobRepository.findById(501L)).thenReturn(Optional.of(sampleJob));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                jobService.deleteJob(501L, "recruiter2@hirestack.com"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(jobRepository, never()).delete(any(Job.class));
    }
}
