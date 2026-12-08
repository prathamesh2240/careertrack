package com.careertrack.controller;

import com.careertrack.dto.analyzer.JdAnalyzeRequest;
import com.careertrack.dto.analyzer.JdAnalyzeResponse;
import com.careertrack.dto.common.ApiResponse;
import com.careertrack.service.JdAnalyzerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analyzer")
@RequiredArgsConstructor
@Tag(name = "JD Analyzer", description = "Keyword-based job description skill match analyzer")
public class JdAnalyzerController {

    private final JdAnalyzerService jdAnalyzerService;

    @PostMapping("/analyze")
    @Operation(summary = "Extract required skills from a job description and compare against profile skills")
    public ResponseEntity<ApiResponse<JdAnalyzeResponse>> analyze(
            @Valid @RequestBody JdAnalyzeRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(jdAnalyzerService.analyze(request.getJobDescription())));
    }
}
