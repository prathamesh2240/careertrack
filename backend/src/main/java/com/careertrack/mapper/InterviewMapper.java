package com.careertrack.mapper;

import com.careertrack.dto.interview.InterviewRequest;
import com.careertrack.dto.interview.InterviewResponse;
import com.careertrack.entity.Interview;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.enums.InterviewResult;
import org.springframework.stereotype.Component;

@Component
public class InterviewMapper {

    public InterviewResponse toResponse(Interview interview) {
        JobApplication app = interview.getJobApplication();
        return InterviewResponse.builder()
                .id(interview.getId())
                .jobApplicationId(app.getId())
                .companyName(app.getCompanyName())
                .jobTitle(app.getJobTitle())
                .interviewDateTime(interview.getInterviewDateTime())
                .interviewRound(interview.getInterviewRound())
                .interviewType(interview.getInterviewType())
                .locationOrUrl(interview.getLocationOrUrl())
                .preparationNotes(interview.getPreparationNotes())
                .feedback(interview.getFeedback())
                .result(interview.getResult())
                .createdAt(interview.getCreatedAt())
                .updatedAt(interview.getUpdatedAt())
                .build();
    }

    public void updateEntity(Interview interview, InterviewRequest request, JobApplication application) {
        interview.setJobApplication(application);
        interview.setInterviewDateTime(request.getInterviewDateTime());
        interview.setInterviewRound(request.getInterviewRound().trim());
        interview.setInterviewType(request.getInterviewType());
        interview.setLocationOrUrl(trimOrNull(request.getLocationOrUrl()));
        interview.setPreparationNotes(trimOrNull(request.getPreparationNotes()));
        interview.setFeedback(trimOrNull(request.getFeedback()));
        interview.setResult(request.getResult() != null ? request.getResult() : InterviewResult.PENDING);
    }

    private String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
