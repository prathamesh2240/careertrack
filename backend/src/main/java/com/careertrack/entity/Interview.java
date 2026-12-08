package com.careertrack.entity;

import com.careertrack.entity.enums.InterviewResult;
import com.careertrack.entity.enums.InterviewType;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "interviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Interview extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_application_id", nullable = false)
    private JobApplication jobApplication;

    @Column(name = "interview_date_time", nullable = false)
    private OffsetDateTime interviewDateTime;

    @Column(name = "interview_round", nullable = false, length = 100)
    private String interviewRound;

    @Enumerated(EnumType.STRING)
    @Column(name = "interview_type", nullable = false, length = 50)
    private InterviewType interviewType;

    @Column(name = "location_or_url", length = 500)
    private String locationOrUrl;

    @Column(name = "preparation_notes", columnDefinition = "TEXT")
    private String preparationNotes;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 30)
    @Builder.Default
    private InterviewResult result = InterviewResult.PENDING;
}
