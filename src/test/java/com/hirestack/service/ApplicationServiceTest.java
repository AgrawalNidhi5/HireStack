package com.hirestack.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationService Unit Tests")
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private User student;
    private User recruiter1;
    private User recruiter2;
    private Job activeJob;
    private Job closedJob;
    private Application sampleApp;

    @BeforeEach
    void setUp() {
        student = new User("John Student", "student@test.com", "pass123", Role.STUDENT);
        student.setId(1L);

        recruiter1 = new User("Jane Recruiter", "recruiter1@hirestack.com", "pass123", Role.RECRUITER);
        recruiter1.setId(2L);

        recruiter2 = new User("Rival Recruiter", "recruiter2@hirestack.com", "pass123", Role.RECRUITER);
        recruiter2.setId(3L);

        activeJob = new Job(
                "Full Stack Developer",
                "Stripe",
                "Build payment processing APIs",
                "San Francisco, CA",
                "Full-time",
                "Java, React, PostgreSQL",
                "120,000 USD"
        );
        activeJob.setId(10L);
        activeJob.setActive(true);
        activeJob.setRecruiter(recruiter1);

        closedJob = new Job(
                "Inactive Role",
                "OldCo",
                "Closed position",
                "Remote",
                "Contract",
                "Legacy",
                "50,000 USD"
        );
        closedJob.setId(11L);
        closedJob.setActive(false);
        closedJob.setRecruiter(recruiter1);

        sampleApp = new Application(student, activeJob);
        sampleApp.setId(100L);
    }

    @Test
    @DisplayName("applyForJob() - Successfully submits application for an active job")
    void applyForJob_Success() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(activeJob));
        when(applicationRepository.existsByStudentIdAndJobId(1L, 10L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> {
            Application a = invocation.getArgument(0);
            a.setId(101L);
            return a;
        });

        Application created = applicationService.applyForJob("student@test.com", 10L);

        assertNotNull(created);
        assertEquals(ApplicationStatus.APPLIED, created.getStatus());
        assertEquals(student, created.getStudent());
        assertEquals(activeJob, created.getJob());

        verify(applicationRepository, times(1)).save(any(Application.class));
    }

    @Test
    @DisplayName("applyForJob() - Throws 403 FORBIDDEN when a recruiter attempts to apply")
    void applyForJob_ThrowsForbidden_WhenNotStudent() {
        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                applicationService.applyForJob("recruiter1@hirestack.com", 10L));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertTrue(ex.getReason().contains("Only students can apply"));
        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    @DisplayName("applyForJob() - Throws 400 BAD REQUEST when the target job is inactive/closed")
    void applyForJob_ThrowsBadRequest_WhenJobInactive() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(jobRepository.findById(11L)).thenReturn(Optional.of(closedJob));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                applicationService.applyForJob("student@test.com", 11L));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertTrue(ex.getReason().contains("no longer active"));
        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    @DisplayName("applyForJob() - Throws 409 CONFLICT on service-layer duplicate check")
    void applyForJob_ThrowsConflict_WhenAlreadyApplied() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(activeJob));
        when(applicationRepository.existsByStudentIdAndJobId(1L, 10L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                applicationService.applyForJob("student@test.com", 10L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertTrue(ex.getReason().contains("already applied"));
        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    @DisplayName("applyForJob() - Catches DataIntegrityViolationException and throws 409 CONFLICT on DB race condition")
    void applyForJob_ThrowsConflict_OnRaceCondition() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(activeJob));
        when(applicationRepository.existsByStudentIdAndJobId(1L, 10L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry for key uk_application_student_job"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                applicationService.applyForJob("student@test.com", 10L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertTrue(ex.getReason().contains("already applied"));
    }

    @Test
    @DisplayName("getMyApplications() - Returns list of applications for authenticated student")
    void getMyApplications_Success() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(applicationRepository.findByStudentIdOrderByAppliedAtDesc(1L)).thenReturn(List.of(sampleApp));

        List<Application> apps = applicationService.getMyApplications("student@test.com");

        assertEquals(1, apps.size());
        assertEquals(sampleApp, apps.get(0));
    }

    @Test
    @DisplayName("getMyApplications() - Throws 403 FORBIDDEN when requested by a recruiter")
    void getMyApplications_ThrowsForbidden_WhenNotStudent() {
        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                applicationService.getMyApplications("recruiter1@hirestack.com"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("getApplicantsForJob() - Returns applicants when caller is the job owner")
    void getApplicantsForJob_Success() {
        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(activeJob));
        when(applicationRepository.findByJobIdOrderByAppliedAtDesc(10L)).thenReturn(List.of(sampleApp));

        List<Application> applicants = applicationService.getApplicantsForJob("recruiter1@hirestack.com", 10L);

        assertEquals(1, applicants.size());
        assertEquals(sampleApp, applicants.get(0));
    }

    @Test
    @DisplayName("getApplicantsForJob() - Throws 403 FORBIDDEN when another recruiter attempts to view candidates")
    void getApplicantsForJob_ThrowsForbidden_WhenRivalRecruiter() {
        when(userRepository.findByEmail("recruiter2@hirestack.com")).thenReturn(Optional.of(recruiter2));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(activeJob));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                applicationService.getApplicantsForJob("recruiter2@hirestack.com", 10L));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertTrue(ex.getReason().contains("manage applications for your own jobs"));
        verify(applicationRepository, never()).findByJobIdOrderByAppliedAtDesc(any());
    }

    @Test
    @DisplayName("updateApplicationStatus() - Updates status to SHORTLISTED when authorized")
    void updateApplicationStatus_Success() {
        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));
        when(applicationRepository.findById(100L)).thenReturn(Optional.of(sampleApp));
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(ApplicationStatus.APPLIED, sampleApp.getStatus());

        Application updated = applicationService.updateApplicationStatus(
                "recruiter1@hirestack.com", 100L, ApplicationStatus.SHORTLISTED);

        assertNotNull(updated);
        assertEquals(ApplicationStatus.SHORTLISTED, updated.getStatus());
        verify(applicationRepository, times(1)).save(sampleApp);
    }

    @Test
    @DisplayName("updateApplicationStatus() - Throws 403 FORBIDDEN when non-owner recruiter attempts to change status")
    void updateApplicationStatus_ThrowsForbidden_WhenRivalRecruiter() {
        when(userRepository.findByEmail("recruiter2@hirestack.com")).thenReturn(Optional.of(recruiter2));
        when(applicationRepository.findById(100L)).thenReturn(Optional.of(sampleApp));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                applicationService.updateApplicationStatus("recruiter2@hirestack.com", 100L, ApplicationStatus.REJECTED));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    @DisplayName("getStudentDashboard() - Aggregates counts and returns student dashboard response")
    void getStudentDashboard_Success() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(applicationRepository.countByStudentId(1L)).thenReturn(5L);
        when(applicationRepository.countByStudentIdAndStatus(1L, ApplicationStatus.APPLIED)).thenReturn(2L);
        when(applicationRepository.countByStudentIdAndStatus(1L, ApplicationStatus.SHORTLISTED)).thenReturn(1L);
        when(applicationRepository.countByStudentIdAndStatus(1L, ApplicationStatus.INTERVIEW)).thenReturn(1L);
        when(applicationRepository.countByStudentIdAndStatus(1L, ApplicationStatus.SELECTED)).thenReturn(1L);
        when(applicationRepository.countByStudentIdAndStatus(1L, ApplicationStatus.REJECTED)).thenReturn(0L);
        when(applicationRepository.findTop5ByStudentIdOrderByAppliedAtDesc(1L)).thenReturn(List.of(sampleApp));
        when(jobRepository.findTop5ByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of(activeJob));

        StudentDashboardResponse response = applicationService.getStudentDashboard("student@test.com");

        assertNotNull(response);
        assertEquals("John Student", response.getName());
        assertEquals(5L, response.getTotalApplications());
        assertEquals(2L, response.getPendingApplications());
        assertEquals(1L, response.getShortlistedApplications());
        assertEquals(1L, response.getInterviewApplications());
        assertEquals(1L, response.getSelectedApplications());
        assertEquals(1, response.getRecentApplications().size());
        assertEquals(1, response.getRecentJobs().size());
    }

    @Test
    @DisplayName("getRecruiterDashboard() - Aggregates jobs and candidate status distribution for recruiter")
    void getRecruiterDashboard_Success() {
        when(userRepository.findByEmail("recruiter1@hirestack.com")).thenReturn(Optional.of(recruiter1));
        when(jobRepository.countByRecruiterId(2L)).thenReturn(3L);
        when(jobRepository.countByRecruiterIdAndActiveTrue(2L)).thenReturn(2L);
        when(applicationRepository.countByRecruiterId(2L)).thenReturn(10L);
        when(applicationRepository.countByStatusForRecruiter(2L)).thenReturn(Collections.emptyList());
        when(applicationRepository.findTop5ByJobRecruiterIdOrderByAppliedAtDesc(2L)).thenReturn(List.of(sampleApp));
        when(jobRepository.findTop5ByRecruiterIdOrderByCreatedAtDesc(2L)).thenReturn(List.of(activeJob));

        RecruiterDashboardResponse response = applicationService.getRecruiterDashboard("recruiter1@hirestack.com");

        assertNotNull(response);
        assertEquals("Jane Recruiter", response.getName());
        assertEquals(3L, response.getTotalJobsPosted());
        assertEquals(2L, response.getActiveJobs());
        assertEquals(10L, response.getTotalApplicants());
        assertEquals(1, response.getRecentApplications().size());
    }
}
