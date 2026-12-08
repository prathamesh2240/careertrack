package com.careertrack.dto.application;

import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.entity.enums.EmploymentType;
import com.careertrack.entity.enums.JobType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationResponse {
    private Long id;
    private Long companyId;
    private String companyName;
    private String jobTitle;
    private String jobDescription;
    private String jobLocation;
    private JobType jobType;
    private EmploymentType employmentType;
    private String salaryRange;
    private String jobUrl;
    private LocalDate appliedDate;
    private LocalDate applicationDeadline;
    private ApplicationStatus status;
    private String notes;
    private int interviewCount;
    private Instant createdAt;
    private Instant updatedAt;
}
