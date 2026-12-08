package com.careertrack.service;

import com.careertrack.dto.common.PagedResponse;
import com.careertrack.dto.company.CompanyRequest;
import com.careertrack.dto.company.CompanyResponse;
import com.careertrack.entity.Company;
import com.careertrack.entity.User;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.mapper.CompanyMapper;
import com.careertrack.repository.CompanyRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final CompanyMapper companyMapper;

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.getReferenceById(userId);

        Company company = Company.builder()
                .user(user)
                .build();
        companyMapper.updateEntity(company, request);

        Company saved = companyRepository.save(company);
        return companyMapper.toResponse(saved, 0L);
    }

    @Transactional(readOnly = true)
    public PagedResponse<CompanyResponse> getAll(String search, Pageable pageable) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<CompanyResponse> page = companyRepository.searchByUserId(userId, search, pageable)
                .map(company -> companyMapper.toResponse(
                        company,
                        jobApplicationRepository.countByCompanyIdAndUserId(company.getId(), userId)
                ));
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllSimple() {
        Long userId = SecurityUtils.getCurrentUserId();
        return companyRepository.findByUserIdOrderByNameAsc(userId).stream()
                .map(c -> companyMapper.toResponse(c, 0L))
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getById(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Company company = findOwnedCompany(id, userId);
        long count = jobApplicationRepository.countByCompanyIdAndUserId(id, userId);
        return companyMapper.toResponse(company, count);
    }

    @Transactional
    public CompanyResponse update(Long id, CompanyRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Company company = findOwnedCompany(id, userId);
        companyMapper.updateEntity(company, request);
        Company saved = companyRepository.save(company);
        long count = jobApplicationRepository.countByCompanyIdAndUserId(id, userId);
        return companyMapper.toResponse(saved, count);
    }

    @Transactional
    public void delete(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Company company = findOwnedCompany(id, userId);
        jobApplicationRepository.detachCompany(id, userId);
        companyRepository.delete(company);
    }

    public Company findOwnedCompany(Long companyId, Long userId) {
        return companyRepository.findByIdAndUserId(companyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
    }
}
