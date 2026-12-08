package com.careertrack.mapper;

import com.careertrack.dto.application.JobApplicationRequest;
import com.careertrack.dto.application.JobApplicationResponse;
import com.careertrack.entity.Company;
import com.careertrack.entity.JobApplication;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public JobApplicationResponse toResponse(JobApplication app) {
        return JobApplicationResponse.builder()
                .id(app.getId())
                .companyId(app.getCompany() != null ? app.getCompany().getId() : null)
                .companyName(app.getCompanyName())
                .jobTitle(app.getJobTitle())
                .jobDescription(app.getJobDescription())
                .jobLocation(app.getJobLocation())
                .jobType(app.getJobType())
                .employmentType(app.getEmploymentType())
                .salaryRange(app.getSalaryRange())
                .jobUrl(app.getJobUrl())
                .appliedDate(app.getAppliedDate())
                .applicationDeadline(app.getApplicationDeadline())
                .status(app.getStatus())
                .notes(app.getNotes())
                .interviewCount(app.getInterviews() != null ? app.getInterviews().size() : 0)
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }

    public void updateEntity(JobApplication app, JobApplicationRequest request, Company company) {
        app.setCompany(company);
        app.setCompanyName(company != null ? company.getName() : request.getCompanyName().trim());
        app.setJobTitle(request.getJobTitle().trim());
        app.setJobDescription(trimOrNull(request.getJobDescription()));
        app.setJobLocation(trimOrNull(request.getJobLocation()));
        app.setJobType(request.getJobType());
        app.setEmploymentType(request.getEmploymentType());
        app.setSalaryRange(trimOrNull(request.getSalaryRange()));
        app.setJobUrl(trimOrNull(request.getJobUrl()));
        app.setAppliedDate(request.getAppliedDate());
        app.setApplicationDeadline(request.getApplicationDeadline());
        app.setStatus(request.getStatus());
        app.setNotes(trimOrNull(request.getNotes()));
    }

    private String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
