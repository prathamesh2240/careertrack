package com.careertrack.mapper;

import com.careertrack.dto.company.CompanyRequest;
import com.careertrack.dto.company.CompanyResponse;
import com.careertrack.entity.Company;
import org.springframework.stereotype.Component;

@Component
public class CompanyMapper {

    public CompanyResponse toResponse(Company company, long applicationCount) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .website(company.getWebsite())
                .industry(company.getIndustry())
                .location(company.getLocation())
                .hrContactName(company.getHrContactName())
                .hrContactEmail(company.getHrContactEmail())
                .hrContactPhone(company.getHrContactPhone())
                .notes(company.getNotes())
                .applicationCount(applicationCount)
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }

    public void updateEntity(Company company, CompanyRequest request) {
        company.setName(request.getName().trim());
        company.setWebsite(trimOrNull(request.getWebsite()));
        company.setIndustry(trimOrNull(request.getIndustry()));
        company.setLocation(trimOrNull(request.getLocation()));
        company.setHrContactName(trimOrNull(request.getHrContactName()));
        company.setHrContactEmail(trimOrNull(request.getHrContactEmail()));
        company.setHrContactPhone(trimOrNull(request.getHrContactPhone()));
        company.setNotes(trimOrNull(request.getNotes()));
    }

    private String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
