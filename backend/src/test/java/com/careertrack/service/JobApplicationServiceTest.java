package com.careertrack.service;

import com.careertrack.dto.application.JobApplicationRequest;
import com.careertrack.dto.application.JobApplicationResponse;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.mapper.ApplicationMapper;
import com.careertrack.repository.CompanyRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.security.CustomUserPrincipal;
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

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private UserRepository userRepository;
    @Spy
    private ApplicationMapper applicationMapper = new ApplicationMapper();

    @InjectMocks
    private JobApplicationService jobApplicationService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .fullName("Test Candidate")
                .email("candidate@example.com")
                .passwordHash("encoded")
                .build();
        CustomUserPrincipal principal = new CustomUserPrincipal(testUser);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createApplication_savesAndReturnsMappedResponse() {
        JobApplicationRequest request = JobApplicationRequest.builder()
                .companyName("Acme Corp")
                .jobTitle("Backend Java Engineer")
                .status(ApplicationStatus.APPLIED)
                .appliedDate(LocalDate.now())
                .build();

        when(userRepository.getReferenceById(1L)).thenReturn(testUser);
        when(jobApplicationRepository.save(any(JobApplication.class))).thenAnswer(inv -> {
            JobApplication saved = inv.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        JobApplicationResponse response = jobApplicationService.create(request);

        assertThat(response.getId()).isEqualTo(42L);
        assertThat(response.getCompanyName()).isEqualTo("Acme Corp");
        assertThat(response.getJobTitle()).isEqualTo("Backend Java Engineer");
        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        verify(jobApplicationRepository).save(any(JobApplication.class));
    }

    @Test
    void getById_whenNotOwnedOrMissing_throwsNotFound() {
        when(jobApplicationRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobApplicationService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
