package com.careertrack.config;

import com.careertrack.entity.*;
import com.careertrack.entity.enums.*;
import com.careertrack.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed-demo", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final CompanyRepository companyRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final InterviewRepository interviewRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        String demoEmail = "demo@careertrack.dev";
        if (userRepository.existsByEmailIgnoreCase(demoEmail)) {
            return;
        }

        User demoUser = userRepository.save(User.builder()
                .fullName("Aarav Sharma")
                .email(demoEmail)
                .passwordHash(passwordEncoder.encode("Demo@1234"))
                .build());

        userProfileRepository.save(UserProfile.builder()
                .user(demoUser)
                .phoneNumber("+91 98765 43210")
                .education("B.E. Computer Engineering, Pune Institute of Computer Technology (2026)")
                .technicalSkills("Java, Spring Boot, Spring Security, PostgreSQL, React, JavaScript, Tailwind CSS, Docker, Git, REST API")
                .targetJobRole("Junior Full-Stack Java Developer")
                .bio("Computer Engineering senior passionate about scalable backend systems in Java/Spring Boot and clean React interfaces.")
                .linkedinUrl("https://linkedin.com/in/aarav-sharma-dev")
                .githubUrl("https://github.com/aarav-sharma-dev")
                .build());

        Company stripe = companyRepository.save(Company.builder()
                .user(demoUser).name("Stripe").website("https://stripe.com").industry("FinTech")
                .location("Bengaluru, India").hrContactName("Neha Kapoor").hrContactEmail("neha.k@stripe-example.com")
                .notes("Strong engineering bar; focus on API design and distributed systems.")
                .build());

        Company atlassian = companyRepository.save(Company.builder()
                .user(demoUser).name("Atlassian").website("https://atlassian.com").industry("Developer Tools")
                .location("Remote / Bengaluru").hrContactName("Rohan Mehta").hrContactEmail("rohan.m@atlassian-example.com")
                .notes("Values clean modular code and system design fundamentals.")
                .build());

        Company razorpay = companyRepository.save(Company.builder()
                .user(demoUser).name("Razorpay").website("https://razorpay.com").industry("Payments")
                .location("Bengaluru, India").hrContactName("Priya Nair")
                .notes("Fast-paced payments stack using Java, Go, and React.")
                .build());

        Company zerodha = companyRepository.save(Company.builder()
                .user(demoUser).name("Zerodha").website("https://zerodha.com").industry("FinTech")
                .location("Bengaluru, India")
                .notes("Engineering-first culture with focus on simplicity and reliability.")
                .build());

        LocalDate today = LocalDate.now();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        JobApplication app1 = jobApplicationRepository.save(JobApplication.builder()
                .user(demoUser).company(stripe).companyName("Stripe")
                .jobTitle("Software Engineer - New Grad")
                .jobDescription("Build reliable payment APIs using Java, Spring Boot, PostgreSQL, REST API, Docker, and React.")
                .jobLocation("Bengaluru, India").jobType(JobType.HYBRID).employmentType(EmploymentType.FULL_TIME)
                .salaryRange("24 - 28 LPA").jobUrl("https://stripe.com/jobs")
                .appliedDate(today.minusDays(18)).applicationDeadline(today.plusDays(12))
                .status(ApplicationStatus.INTERVIEW)
                .notes("Cleared OA with 100% test cases. Preparing for system design & coding round.")
                .build());

        JobApplication app2 = jobApplicationRepository.save(JobApplication.builder()
                .user(demoUser).company(atlassian).companyName("Atlassian")
                .jobTitle("Associate Software Engineer (Java)")
                .jobDescription("Develop cloud collaboration microservices with Java, Spring Boot, Microservices, AWS, PostgreSQL, and Kubernetes.")
                .jobLocation("Remote").jobType(JobType.REMOTE).employmentType(EmploymentType.FULL_TIME)
                .salaryRange("22 - 26 LPA").jobUrl("https://atlassian.com/company/careers")
                .appliedDate(today.minusDays(35))
                .status(ApplicationStatus.SELECTED)
                .notes("Received verbal offer after values & system design rounds!")
                .build());

        JobApplication app3 = jobApplicationRepository.save(JobApplication.builder()
                .user(demoUser).company(razorpay).companyName("Razorpay")
                .jobTitle("Backend Engineering Intern")
                .jobDescription("Work on high-throughput Java, Spring Boot, Redis, PostgreSQL, and Kafka services.")
                .jobLocation("Bengaluru, India").jobType(JobType.ONSITE).employmentType(EmploymentType.INTERNSHIP)
                .salaryRange("50,000 / month")
                .appliedDate(today.minusDays(9)).applicationDeadline(today.plusDays(5))
                .status(ApplicationStatus.ASSESSMENT)
                .notes("HackerRank test due this weekend.")
                .build());

        jobApplicationRepository.saveAll(List.of(
                JobApplication.builder()
                        .user(demoUser).company(zerodha).companyName("Zerodha")
                        .jobTitle("Full-Stack Developer")
                        .jobDescription("Build trading dashboards with React, TypeScript, PostgreSQL, and REST APIs.")
                        .jobLocation("Bengaluru, India").jobType(JobType.HYBRID).employmentType(EmploymentType.FULL_TIME)
                        .salaryRange("16 - 20 LPA")
                        .appliedDate(today.minusDays(4))
                        .status(ApplicationStatus.APPLIED)
                        .notes("Submitted resume + GitHub portfolio.")
                        .build(),
                JobApplication.builder()
                        .user(demoUser).companyName("Postman")
                        .jobTitle("Software Engineer - API Platform")
                        .jobDescription("Design developer tools with Node.js, React, JavaScript, Docker, and AWS.")
                        .jobLocation("Bengaluru, India").jobType(JobType.HYBRID).employmentType(EmploymentType.FULL_TIME)
                        .salaryRange("18 - 22 LPA")
                        .appliedDate(today.minusMonths(1).minusDays(12))
                        .status(ApplicationStatus.REJECTED)
                        .notes("Rejected after final round; need stronger GraphQL prep.")
                        .build(),
                JobApplication.builder()
                        .user(demoUser).companyName("BrowserStack")
                        .jobTitle("Java Backend Engineer")
                        .jobDescription("Java, Spring Boot, Docker, Kubernetes, CI/CD, and MySQL.")
                        .jobLocation("Mumbai, India").jobType(JobType.HYBRID).employmentType(EmploymentType.FULL_TIME)
                        .appliedDate(today.minusMonths(2).minusDays(5))
                        .status(ApplicationStatus.SAVED)
                        .notes("Save for next week after tailoring resume.")
                        .build()
        ));

        interviewRepository.saveAll(List.of(
                Interview.builder()
                        .user(demoUser).jobApplication(app1)
                        .interviewDateTime(now.plusDays(2).withHour(11).withMinute(0))
                        .interviewRound("Round 2 - Backend Coding & API Design")
                        .interviewType(InterviewType.TECHNICAL)
                        .locationOrUrl("https://meet.google.com/careertrack-demo-1")
                        .preparationNotes("Review idempotency keys, REST status codes, and concurrency in Java.")
                        .result(InterviewResult.PENDING)
                        .build(),
                Interview.builder()
                        .user(demoUser).jobApplication(app1)
                        .interviewDateTime(now.minusDays(6).withHour(15).withMinute(30))
                        .interviewRound("Round 1 - Technical Screening")
                        .interviewType(InterviewType.VIDEO)
                        .locationOrUrl("https://zoom.us/j/demo-screening")
                        .preparationNotes("DSA + Spring Boot fundamentals.")
                        .feedback("Strong problem-solving and clean Java code.")
                        .result(InterviewResult.PASSED)
                        .build(),
                Interview.builder()
                        .user(demoUser).jobApplication(app2)
                        .interviewDateTime(now.minusDays(15).withHour(14).withMinute(0))
                        .interviewRound("Final - Engineering Manager & Values")
                        .interviewType(InterviewType.HR)
                        .locationOrUrl("https://atlassian.zoom.us/demo")
                        .feedback("Great alignment with team values. Offer extended.")
                        .result(InterviewResult.PASSED)
                        .build()
        ));

        log.info("Seeded CareerTrack demo data for {}", demoEmail);
    }
}
