package com.careertrack.service;

import com.careertrack.dto.application.JobApplicationRequest;
import com.careertrack.dto.application.JobApplicationResponse;
import com.careertrack.dto.common.PagedResponse;
import com.careertrack.entity.Company;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.mapper.ApplicationMapper;
import com.careertrack.repository.CompanyRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ApplicationMapper applicationMapper;

    @Transactional
    public JobApplicationResponse create(JobApplicationRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.getReferenceById(userId);
        Company company = resolveCompany(request.getCompanyId(), userId);

        JobApplication application = JobApplication.builder()
                .user(user)
                .build();
        applicationMapper.updateEntity(application, request, company);

        JobApplication saved = jobApplicationRepository.save(application);
        return applicationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<JobApplicationResponse> getAll(ApplicationStatus status, String search, Pageable pageable) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<JobApplicationResponse> page = jobApplicationRepository
                .searchApplications(userId, status, search, pageable)
                .map(applicationMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public JobApplicationResponse getById(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        JobApplication application = findOwnedApplication(id, userId);
        return applicationMapper.toResponse(application);
    }

    @Transactional
    public JobApplicationResponse update(Long id, JobApplicationRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        JobApplication application = findOwnedApplication(id, userId);
        Company company = resolveCompany(request.getCompanyId(), userId);

        applicationMapper.updateEntity(application, request, company);
        JobApplication saved = jobApplicationRepository.save(application);
        return applicationMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        JobApplication application = findOwnedApplication(id, userId);
        jobApplicationRepository.delete(application);
    }

    public JobApplication findOwnedApplication(Long id, Long userId) {
        return jobApplicationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found with id: " + id));
    }

    private Company resolveCompany(Long companyId, Long userId) {
        if (companyId == null) {
            return null;
        }
        return companyRepository.findByIdAndUserId(companyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
    }
}
