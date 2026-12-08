package com.careertrack.service;

import com.careertrack.dto.dashboard.DashboardStatsResponse;
import com.careertrack.entity.Interview;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.entity.enums.InterviewResult;
import com.careertrack.entity.enums.InterviewType;
import com.careertrack.mapper.ApplicationMapper;
import com.careertrack.mapper.InterviewMapper;
import com.careertrack.repository.InterviewRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.security.CustomUserPrincipal;
import com.careertrack.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;
    @Mock
    private InterviewRepository interviewRepository;
    @Spy
    private ApplicationMapper applicationMapper = new ApplicationMapper();
    @Spy
    private InterviewMapper interviewMapper = new InterviewMapper();

    @InjectMocks
    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        User user = User.builder().id(10L).fullName("Alex").email("alex@test.com").passwordHash("x").build();
        CustomUserPrincipal principal = new CustomUserPrincipal(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getStats_computesAccurateCountsAndSuccessRate() {
        JobApplication app1 = JobApplication.builder().id(1L).companyName("A").jobTitle("Dev").status(ApplicationStatus.APPLIED).build();
        app1.setCreatedAt(Instant.now());
        JobApplication app2 = JobApplication.builder().id(2L).companyName("B").jobTitle("Dev").status(ApplicationStatus.INTERVIEW).build();
        app2.setCreatedAt(Instant.now());
        JobApplication app3 = JobApplication.builder().id(3L).companyName("C").jobTitle("Dev").status(ApplicationStatus.SELECTED).build();
        app3.setCreatedAt(Instant.now());
        JobApplication app4 = JobApplication.builder().id(4L).companyName("D").jobTitle("Dev").status(ApplicationStatus.REJECTED).build();
        app4.setCreatedAt(Instant.now());

        Interview upcoming = Interview.builder()
                .id(1L).jobApplication(app2).interviewRound("Tech").interviewType(InterviewType.VIDEO)
                .interviewDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(2))
                .result(InterviewResult.PENDING).build();

        when(jobApplicationRepository.findByUserId(10L)).thenReturn(List.of(app1, app2, app3, app4));
        when(jobApplicationRepository.findTop5ByUserIdOrderByUpdatedAtDesc(10L)).thenReturn(List.of(app1, app2));
        when(interviewRepository.findAllByUserIdWithApplication(10L)).thenReturn(List.of(upcoming));

        DashboardStatsResponse stats = dashboardService.getStats();

        assertThat(stats.getTotalApplications()).isEqualTo(4);
        assertThat(stats.getInProgressApplications()).isEqualTo(2);
        assertThat(stats.getOffersReceived()).isEqualTo(1);
        assertThat(stats.getRejectedApplications()).isEqualTo(1);
        assertThat(stats.getInterviewsScheduled()).isEqualTo(1);
        assertThat(stats.getUpcomingInterviews()).isEqualTo(1);
        assertThat(stats.getSuccessRate()).isEqualTo(25.0);
    }
}
