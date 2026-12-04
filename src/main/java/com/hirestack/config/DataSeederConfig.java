
package com.hirestack.config;

import com.hirestack.entity.Application;
import com.hirestack.entity.Job;
import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.ApplicationRepository;
import com.hirestack.repository.JobRepository;
import com.hirestack.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataSeederConfig {

    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Value("${RECRUITER_PASSWORD}")
    private String recruiterPassword;

    private static final Logger logger =
            LoggerFactory.getLogger(DataSeederConfig.class);

    @Bean
    public CommandLineRunner seedDefaultData(
            UserRepository userRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // 1. Seed Default Administrator
            String adminEmail = "admin@hirestack.com";

            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = new User(
                        "System Administrator",
                        adminEmail,
                        passwordEncoder.encode(adminPassword),
                        Role.ADMIN
                );

                userRepository.save(admin);

                logger.info(
                        "Default administrator account initialized: {}",
                        adminEmail
                );
            }

            // 2. Ensure Main Recruiter Exists
            String recruiterEmail = "recruiter@hirestack.com";

            User recruiter = userRepository
                    .findByEmail(recruiterEmail)
                    .orElseGet(() -> {

                        User r = new User(
                                "HireStack Recruiter",
                                recruiterEmail,
                                passwordEncoder.encode(recruiterPassword),
                                Role.RECRUITER
                        );

                        return userRepository.save(r);
                    });

            // 3. Clean up leftover automated test jobs
            List<Job> allJobs = jobRepository.findAll();

            for (Job j : allJobs) {

                String title = j.getTitle() != null
                        ? j.getTitle().toLowerCase()
                        : "";

                if (title.contains("integration test job")
                        || title.contains("qa engineer")
                        || title.contains("backend engineer 179196")
                        || title.contains("hacked job")) {

                    List<Application> apps =
                            applicationRepository
                                    .findByJobIdOrderByAppliedAtDesc(j.getId());

                    if (!apps.isEmpty()) {
                        applicationRepository.deleteAll(apps);
                    }

                    jobRepository.delete(j);

                    logger.info(
                            "Cleaned up test artifact job: #{} - {}",
                            j.getId(),
                            j.getTitle()
                    );
                }
            }

            // 4. Seed fictional demonstration jobs
            seedRealisticJobs(jobRepository, recruiter);
        };
    }

    private void seedRealisticJobs(
            JobRepository jobRepository,
            User recruiter) {

        // Sample listings for demonstration purposes only.
        // These do not represent verified company vacancies.

        List<JobSpec> specs = List.of(

                new JobSpec(
                        "SDE-1 (Java & Distributed Systems)",
                        "Razorpay",
                        "Build high-throughput, low-latency payment processing pipelines handling billions in monthly volume. Design resilient microservices with circuit breakers, idempotency keys, and event-driven architectures.",
                        "Bangalore, India",
                        "Full-Time",
                        "Java 17, Spring Boot, Kafka, MySQL, Redis, AWS",
                        "22 - 28 LPA"
                ),

                new JobSpec(
                        "Full Stack Engineer (React + Spring Boot)",
                        "Swiggy",
                        "Develop high-performance consumer delivery dispatch and partner portals. Collaborate with cross-functional product teams to deliver real-time order tracking with 99.99% availability.",
                        "Bangalore, India",
                        "Full-Time",
                        "Java, Spring Boot, React 19, TypeScript, Docker, Redis",
                        "20 - 26 LPA"
                ),

                new JobSpec(
                        "Backend Systems Engineer",
                        "Atlassian",
                        "Architect scalable cloud services supporting millions of engineering teams worldwide. Optimize database queries, caching strategies, distributed transactions, and REST API response times.",
                        "Bangalore / Remote",
                        "Full-Time",
                        "Java, Spring Boot, Microservices, Kubernetes, PostgreSQL",
                        "34 - 44 LPA"
                ),

                new JobSpec(
                        "Junior Frontend Engineer",
                        "CRED",
                        "Craft pixel-perfect, delightful mobile-first web experiences with buttery 60fps animations, intuitive onboarding flows, and strict accessibility & Core Web Vitals standards.",
                        "Bangalore, India",
                        "Full-Time",
                        "React, Next.js, TypeScript, Tailwind CSS, Web Vitals",
                        "18 - 25 LPA"
                ),

                new JobSpec(
                        "Software Engineer Intern (Summer 2026)",
                        "Microsoft",
                        "3-month summer internship working with engineering mentors on core Azure cloud infrastructure, AI services, and developer tooling. Pre-placement offer (PPO) eligible.",
                        "Hyderabad, India",
                        "Internship",
                        "Data Structures, Algorithms, Java, C++, Problem Solving",
                        "85,000 / month"
                ),

                new JobSpec(
                        "Data Engineering Intern",
                        "Flipkart",
                        "Build and maintain automated ETL pipelines aggregating billions of catalog and search events to power product recommendation engines, search indexing, and fraud detection.",
                        "Bangalore, India",
                        "Internship",
                        "Python, SQL, Apache Spark, BigQuery, Airflow, Kafka",
                        "65,000 / month"
                ),

                new JobSpec(
                        "Associate Cloud & DevOps Engineer",
                        "Zomato",
                        "Ensure rock-solid infrastructure uptime during peak ordering spikes. Implement automated canary deployments, autoscaling policies, Prometheus monitoring, and Terraform IaC.",
                        "Gurgaon, India",
                        "Full-Time",
                        "AWS, Docker, Kubernetes, Terraform, Prometheus, CI/CD",
                        "17 - 23 LPA"
                ),

                new JobSpec(
                        "Product Engineer (FinTech)",
                        "PhonePe",
                        "Develop transaction reconciliation engines, instant refund microservices, and merchant settlement APIs handling peak UPI traffic of over 50,000 transactions per second.",
                        "Bangalore, India",
                        "Full-Time",
                        "Java 17, Spring Boot, MySQL, MongoDB, Kafka, Redis",
                        "22 - 30 LPA"
                )
        );

        for (JobSpec spec : specs) {

            java.util.Optional<Job> existingJob =
                    jobRepository.findAll()
                            .stream()
                            .filter(j ->
                                    j.getTitle().equalsIgnoreCase(spec.title())
                                            && j.getCompany().equalsIgnoreCase(spec.company()))
                            .findFirst();

            if (existingJob.isPresent()) {

                Job job = existingJob.get();
                job.setSalary(spec.salary());
                jobRepository.save(job);

            } else {

                Job job = new Job(
                        spec.title(),
                        spec.company(),
                        spec.description(),
                        spec.location(),
                        spec.jobType(),
                        spec.skills(),
                        spec.salary()
                );

                job.setActive(true);
                job.setRecruiter(recruiter);

                jobRepository.save(job);

                logger.info(
                        "Seeded premier tech job: {} at {}",
                        spec.title(),
                        spec.company()
                );
            }
        }
    }

    private record JobSpec(
            String title,
            String company,
            String description,
            String location,
            String jobType,
            String skills,
            String salary
    ) {}
}
