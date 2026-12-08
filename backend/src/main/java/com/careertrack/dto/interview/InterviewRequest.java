package com.careertrack.dto.interview;

import com.careertrack.entity.enums.InterviewResult;
import com.careertrack.entity.enums.InterviewType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewRequest {

    @NotNull(message = "Job application ID is required")
    private Long jobApplicationId;

    @NotNull(message = "Interview date and time is required")
    private OffsetDateTime interviewDateTime;

    @NotBlank(message = "Interview round is required")
    @Size(max = 100, message = "Interview round must not exceed 100 characters")
    private String interviewRound;

    @NotNull(message = "Interview type is required")
    private InterviewType interviewType;

    @Size(max = 500, message = "Location or meeting URL must not exceed 500 characters")
    private String locationOrUrl;

    private String preparationNotes;

    private String feedback;

    private InterviewResult result;
}
