package com.careertrack.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyActivityResponse {
    private String month;
    private String label;
    private long applications;
    private long interviews;
    private long offers;
}
