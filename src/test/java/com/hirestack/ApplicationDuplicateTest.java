package com.hirestack;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ApplicationDuplicateTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private Long testJobId;
    private String studentToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        String uniqueSuffix = String.valueOf(System.currentTimeMillis());

        User testStudent = userRepository.save(new User(
                "Dup Student " + uniqueSuffix,
                "dup_student_" + uniqueSuffix + "@hirestack.test",
                passwordEncoder.encode(java.util.UUID.randomUUID().toString()),
                Role.STUDENT
        ));

        User testRecruiter = userRepository.save(new User(
                "Dup Recruiter " + uniqueSuffix,
                "dup_recruiter_" + uniqueSuffix + "@hirestack.test",
                passwordEncoder.encode(java.util.UUID.randomUUID().toString()),
                Role.RECRUITER
        ));

        Job job = new Job(
                "QA Engineer " + uniqueSuffix,
                "HireStack Labs",
                "Automated testing role",
                "Remote",
                "Full-time",
                "JUnit, Mockito, Spring",
                "15-20 LPA"
        );
        job.setActive(true);
        job.setRecruiter(testRecruiter);
        Job savedJob = jobRepository.save(job);
        testJobId = savedJob.getId();

        studentToken = jwtService.generateToken(testStudent.getEmail(), "STUDENT");
    }

    @AfterEach
    void tearDown() {
        if (testJobId != null) {
            applicationRepository.findByJobIdOrderByAppliedAtDesc(testJobId).forEach(applicationRepository::delete);
            jobRepository.findById(testJobId).ifPresent(jobRepository::delete);
        }
    }

    @Test
    @DisplayName("Duplicate application submission dynamically returns 409 Conflict")
    void testDuplicateApplicationReturns409Conflict() throws Exception {
        // First application: 201 Created
        mockMvc.perform(post("/api/applications/jobs/" + testJobId)
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"));

        // Second application to the exact same job: 409 Conflict
        mockMvc.perform(post("/api/applications/jobs/" + testJobId)
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("You have already applied for this job"));
    }
}

