package com.careertrack.dto.interview;

import com.careertrack.entity.enums.InterviewResult;
import com.careertrack.entity.enums.InterviewType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewResponse {
    private Long id;
    private Long jobApplicationId;
    private String companyName;
    private String jobTitle;
    private OffsetDateTime interviewDateTime;
    private String interviewRound;
    private InterviewType interviewType;
    private String locationOrUrl;
    private String preparationNotes;
    private String feedback;
    private InterviewResult result;
    private Instant createdAt;
    private Instant updatedAt;
}
