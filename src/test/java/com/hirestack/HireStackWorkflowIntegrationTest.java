package com.hirestack;

import com.hirestack.entity.ApplicationStatus;
import com.hirestack.entity.Job;
import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.ApplicationRepository;
import com.hirestack.repository.JobRepository;
import com.hirestack.repository.UserRepository;
import com.hirestack.security.JwtService;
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

    private String studentToken;
    private String recruiterToken;
    private String otherRecruiterToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // Ensure test users exist
        User student = userRepository.findByEmail("nidhi@test.com").orElseGet(() -> {
            User u = new User("Nidhi", "nidhi@test.com", passwordEncoder.encode("REMOVED_DEMO_PASSWORD"), Role.STUDENT);
            return userRepository.save(u);
        });

        User recruiter = userRepository.findByEmail("recruiter@hirestack.com").orElseGet(() -> {
            User u = new User("HireStack Recruiter", "recruiter@hirestack.com", passwordEncoder.encode("REMOVED_DEMO_PASSWORD"), Role.RECRUITER);
            return userRepository.save(u);
        });

        User otherRecruiter = userRepository.findByEmail("other.recruiter@hirestack.com").orElseGet(() -> {
            User u = new User("Other Recruiter", "other.recruiter@hirestack.com", passwordEncoder.encode("REMOVED_DEMO_PASSWORD"), Role.RECRUITER);
            return userRepository.save(u);
        });

        studentToken = jwtService.generateToken(student.getEmail(), "STUDENT");
        recruiterToken = jwtService.generateToken(recruiter.getEmail(), "RECRUITER");
        otherRecruiterToken = jwtService.generateToken(otherRecruiter.getEmail(), "RECRUITER");
    }

    @Test
    @DisplayName("Duplicate application submission returns 409 Conflict with JSON message")
    void testDuplicateApplicationReturns409() throws Exception {
        // Nidhi has already applied for job 2
        mockMvc.perform(post("/api/applications/jobs/2")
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
    @DisplayName("Recruiter cannot modify another recruiter's job")
    void testRecruiterCannotModifyOtherRecruiterJob() throws Exception {
        // Job 1 and 2 belong to recruiter@hirestack.com.
        // otherRecruiterToken attempts to update Job 2.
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

        mockMvc.perform(put("/api/recruiter/jobs/2")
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
        mockMvc.perform(patch("/api/applications/1/status")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEW"));

        // Invalid status update
        String invalidPayload = "{\"status\": \"INVALID_STATUS\"}";
        mockMvc.perform(patch("/api/applications/1/status")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
