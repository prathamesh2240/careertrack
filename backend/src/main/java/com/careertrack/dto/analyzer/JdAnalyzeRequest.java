package com.careertrack.dto.analyzer;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JdAnalyzeRequest {

    @NotBlank(message = "Job description text is required")
    private String jobDescription;
}
