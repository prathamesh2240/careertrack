package com.careertrack.dto.dashboard;

import com.careertrack.dto.application.JobApplicationResponse;
import com.careertrack.dto.interview.InterviewResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    private long totalApplications;
    private long inProgressApplications;
    private long interviewsScheduled;
    private long upcomingInterviews;
    private long passedInterviews;
    private long offersReceived;
    private long rejectedApplications;
    private double successRate;
    private List<JobApplicationResponse> recentApplications;
    private List<InterviewResponse> upcomingInterviewList;
}
