package com.hirestack;

import com.hirestack.entity.Application;
import com.hirestack.entity.ApplicationStatus;
import com.hirestack.entity.Job;
import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.ApplicationRepository;
import com.hirestack.repository.JobRepository;
import com.hirestack.repository.UserRepository;
import com.hirestack.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class HireStackWorkflowIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private User student;
    private User recruiter;
    private User otherRecruiter;

    private String studentToken;
    private String recruiterToken;
    private String otherRecruiterToken;

    private Job recruiterJob;
    private Application testApplication;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        String suffix = String.valueOf(System.currentTimeMillis() % 100000);

        student = userRepository.findByEmail("nidhi@test.com").orElseGet(() ->
                userRepository.save(new User("Nidhi", "nidhi@test.com", passwordEncoder.encode(java.util.UUID.randomUUID().toString()), Role.STUDENT))
        );

        recruiter = userRepository.findByEmail("recruiter@hirestack.com").orElseGet(() ->
                userRepository.save(new User("HireStack Recruiter", "recruiter@hirestack.com", passwordEncoder.encode(java.util.UUID.randomUUID().toString()), Role.RECRUITER))
        );

        otherRecruiter = userRepository.findByEmail("other.recruiter@hirestack.com").orElseGet(() ->
                userRepository.save(new User("Other Recruiter", "other.recruiter@hirestack.com", passwordEncoder.encode(java.util.UUID.randomUUID().toString()), Role.RECRUITER))
        );

        studentToken = jwtService.generateToken(student.getEmail(), "STUDENT");
        recruiterToken = jwtService.generateToken(recruiter.getEmail(), "RECRUITER");
        otherRecruiterToken = jwtService.generateToken(otherRecruiter.getEmail(), "RECRUITER");

        // Dynamically create a job owned by recruiter
        Job job = new Job(
                "Integration Test Job " + suffix,
                "HireStack Tech",
                "Scalable software architecture",
                "Remote",
                "Full-time",
                "Java 17, Spring Boot, MySQL",
                "20-30 LPA"
        );
        job.setActive(true);
        job.setRecruiter(recruiter);
        recruiterJob = jobRepository.save(job);

        // Dynamically create an application for status tests
        testApplication = applicationRepository.save(new Application(student, recruiterJob));
    }

    @AfterEach
    void tearDown() {
        if (testApplication != null && testApplication.getId() != null) {
            applicationRepository.findById(testApplication.getId()).ifPresent(applicationRepository::delete);
        }
        if (recruiterJob != null && recruiterJob.getId() != null) {
            applicationRepository.findByJobIdOrderByAppliedAtDesc(recruiterJob.getId()).forEach(applicationRepository::delete);
            jobRepository.findById(recruiterJob.getId()).ifPresent(jobRepository::delete);
        }
    }

    @Test
    @DisplayName("Duplicate application submission dynamically returns 409 Conflict")
    void testDuplicateApplicationReturns409() throws Exception {
        // student has already applied for recruiterJob in setUp()
        mockMvc.perform(post("/api/applications/jobs/" + recruiterJob.getId())
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("You have already applied for this job"));
    }

    @Test
    @DisplayName("Student cannot access recruiter endpoints - returns 403 Forbidden")
    void testStudentCannotAccessRecruiterEndpoints() throws Exception {
        mockMvc.perform(get("/api/recruiter/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("Recruiter cannot access student endpoints - returns 403 Forbidden")
    void testRecruiterCannotAccessStudentEndpoints() throws Exception {
        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("Unauthenticated request returns 401 Unauthorized")
    void testUnauthenticatedAccessReturns401() throws Exception {
        mockMvc.perform(get("/api/applications/my"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("Public job search works without authentication")
    void testPublicJobSearch() throws Exception {
        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Public paged job search returns Page metadata with content")
    void testPagedJobSearchReturnsPageMetadata() throws Exception {
        mockMvc.perform(get("/api/jobs?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.size").value(2));
    }

    @Test
    @DisplayName("User profile endpoint returns authenticated user details")
    void testUserProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/users/profile")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(student.getEmail()))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.name").value(student.getName()));
    }

    @Test
    @DisplayName("Student dashboard returns real statistics")
    void testStudentDashboard() throws Exception {
        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nidhi@test.com"))
                .andExpect(jsonPath("$.totalApplications").isNumber());
    }

    @Test
    @DisplayName("Recruiter dashboard returns real statistics")
    void testRecruiterDashboard() throws Exception {
        mockMvc.perform(get("/api/recruiter/dashboard")
                        .header("Authorization", "Bearer " + recruiterToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("recruiter@hirestack.com"))
                .andExpect(jsonPath("$.totalJobsPosted").isNumber());
    }

    @Test
    @DisplayName("Recruiter cannot modify another recruiter's job dynamically")
    void testRecruiterCannotModifyOtherRecruiterJob() throws Exception {
        String updatePayload = """
                {
                    "title": "Hacked Job Title",
                    "company": "Hacked Company",
                    "description": "Unauthorized modification",
                    "location": "Remote",
                    "jobType": "Full-Time",
                    "skills": "Java"
                }
                """;

        // otherRecruiter attempts to modify recruiterJob
        mockMvc.perform(put("/api/recruiter/jobs/" + recruiterJob.getId())
                        .header("Authorization", "Bearer " + otherRecruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("Recruiter can update status and invalid status is rejected with 400")
    void testStatusUpdateWorkflow() throws Exception {
        // Valid status update to INTERVIEW
        String validPayload = "{\"status\": \"INTERVIEW\"}";
        mockMvc.perform(patch("/api/applications/" + testApplication.getId() + "/status")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"));

        // Invalid status update
        String invalidPayload = "{\"status\": \"INVALID_STATUS\"}";
        mockMvc.perform(patch("/api/applications/" + testApplication.getId() + "/status")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}

