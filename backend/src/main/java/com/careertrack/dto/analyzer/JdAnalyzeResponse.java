package com.careertrack.dto.analyzer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JdAnalyzeResponse {
    private List<String> extractedSkills;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private int matchPercentage;
    private String methodologyNote;
}
