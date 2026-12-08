package com.careertrack.dto.dashboard;

import com.careertrack.entity.enums.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusDistributionResponse {
    private ApplicationStatus status;
    private String label;
    private long count;
    private double percentage;
}
