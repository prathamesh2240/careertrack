package com.careertrack.dto.application;

import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.entity.enums.EmploymentType;
import com.careertrack.entity.enums.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationRequest {

    private Long companyId;

    @NotBlank(message = "Company name is required")
    @Size(max = 150, message = "Company name must not exceed 150 characters")
    private String companyName;

    @NotBlank(message = "Job title is required")
    @Size(max = 150, message = "Job title must not exceed 150 characters")
    private String jobTitle;

    private String jobDescription;

    @Size(max = 150, message = "Job location must not exceed 150 characters")
    private String jobLocation;

    private JobType jobType;

    private EmploymentType employmentType;

    @Size(max = 100, message = "Salary range must not exceed 100 characters")
    private String salaryRange;

    @Size(max = 500, message = "Job URL must not exceed 500 characters")
    private String jobUrl;

    private LocalDate appliedDate;

    private LocalDate applicationDeadline;

    @NotNull(message = "Application status is required")
    private ApplicationStatus status;

    private String notes;
}
