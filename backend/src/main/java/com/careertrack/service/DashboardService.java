package com.careertrack.service;

import com.careertrack.dto.application.JobApplicationResponse;
import com.careertrack.dto.dashboard.DashboardStatsResponse;
import com.careertrack.dto.dashboard.MonthlyActivityResponse;
import com.careertrack.dto.dashboard.StatusDistributionResponse;
import com.careertrack.dto.interview.InterviewResponse;
import com.careertrack.entity.Interview;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.entity.enums.InterviewResult;
import com.careertrack.mapper.ApplicationMapper;
import com.careertrack.mapper.InterviewMapper;
import com.careertrack.repository.InterviewRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final DateTimeFormatter MONTH_LABEL_FMT = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final JobApplicationRepository jobApplicationRepository;
    private final InterviewRepository interviewRepository;
    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<JobApplication> applications = jobApplicationRepository.findByUserId(userId);
        List<Interview> interviews = interviewRepository.findAllByUserIdWithApplication(userId);

        long total = applications.size();
        long inProgress = applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.APPLIED
                        || a.getStatus() == ApplicationStatus.ASSESSMENT
                        || a.getStatus() == ApplicationStatus.INTERVIEW)
                .count();
        long offers = applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.SELECTED)
                .count();
        long rejected = applications.stream()
                .filter(a -> a.getStatus() == ApplicationStatus.REJECTED)
                .count();

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        long interviewsScheduled = interviews.size();
        long upcomingCount = interviews.stream()
                .filter(i -> i.getResult() == InterviewResult.PENDING && i.getInterviewDateTime().isAfter(now))
                .count();
        long passedInterviews = interviews.stream()
                .filter(i -> i.getResult() == InterviewResult.PASSED)
                .count();

        double successRate = total == 0 ? 0.0 : Math.round((offers * 1000.0) / total) / 10.0;

        List<JobApplicationResponse> recentApps = jobApplicationRepository
                .findTop5ByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(applicationMapper::toResponse)
                .toList();

        List<InterviewResponse> upcomingList = interviews.stream()
                .filter(i -> i.getResult() == InterviewResult.PENDING && i.getInterviewDateTime().isAfter(now))
                .limit(5)
                .map(interviewMapper::toResponse)
                .toList();

        return DashboardStatsResponse.builder()
                .totalApplications(total)
                .inProgressApplications(inProgress)
                .interviewsScheduled(interviewsScheduled)
                .upcomingInterviews(upcomingCount)
                .passedInterviews(passedInterviews)
                .offersReceived(offers)
                .rejectedApplications(rejected)
                .successRate(successRate)
                .recentApplications(recentApps)
                .upcomingInterviewList(upcomingList)
                .build();
    }

    @Transactional(readOnly = true)
    public List<MonthlyActivityResponse> getMonthlyActivity() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<JobApplication> applications = jobApplicationRepository.findByUserId(userId);
        List<Interview> interviews = interviewRepository.findAllByUserIdWithApplication(userId);

        YearMonth current = YearMonth.now(ZoneOffset.UTC);
        Map<YearMonth, long[]> buckets = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            buckets.put(current.minusMonths(i), new long[]{0L, 0L, 0L});
        }

        for (JobApplication app : applications) {
            YearMonth ym = app.getAppliedDate() != null
                    ? YearMonth.from(app.getAppliedDate())
                    : YearMonth.from(app.getCreatedAt().atOffset(ZoneOffset.UTC));
            long[] counts = buckets.get(ym);
            if (counts != null) {
                counts[0]++;
                if (app.getStatus() == ApplicationStatus.SELECTED) {
                    counts[2]++;
                }
            }
        }

        for (Interview interview : interviews) {
            YearMonth ym = YearMonth.from(interview.getInterviewDateTime());
            long[] counts = buckets.get(ym);
            if (counts != null) {
                counts[1]++;
            }
        }

        List<MonthlyActivityResponse> result = new ArrayList<>();
        for (Map.Entry<YearMonth, long[]> entry : buckets.entrySet()) {
            YearMonth ym = entry.getKey();
            long[] c = entry.getValue();
            result.add(MonthlyActivityResponse.builder()
                    .month(ym.toString())
                    .label(ym.format(MONTH_LABEL_FMT))
                    .applications(c[0])
                    .interviews(c[1])
                    .offers(c[2])
                    .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<StatusDistributionResponse> getStatusDistribution() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<JobApplication> applications = jobApplicationRepository.findByUserId(userId);
        long total = applications.size();

        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s, 0L);
        }
        for (JobApplication app : applications) {
            counts.merge(app.getStatus(), 1L, Long::sum);
        }

        List<StatusDistributionResponse> result = new ArrayList<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            long count = counts.getOrDefault(status, 0L);
            double pct = total == 0 ? 0.0 : Math.round((count * 1000.0) / total) / 10.0;
            result.add(StatusDistributionResponse.builder()
                    .status(status)
                    .label(formatStatusLabel(status))
                    .count(count)
                    .percentage(pct)
                    .build());
        }
        return result;
    }

    private String formatStatusLabel(ApplicationStatus status) {
        String lower = status.name().toLowerCase(Locale.ENGLISH);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
