package com.careertrack.controller;

import com.careertrack.dto.common.ApiResponse;
import com.careertrack.dto.common.PagedResponse;
import com.careertrack.dto.interview.InterviewRequest;
import com.careertrack.dto.interview.InterviewResponse;
import com.careertrack.entity.enums.InterviewResult;
import com.careertrack.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
@Tag(name = "Interviews", description = "Schedule and manage job interviews")
public class InterviewController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "interviewDateTime", "createdAt", "result", "interviewRound"
    );

    private final InterviewService interviewService;

    @PostMapping
    @Operation(summary = "Schedule a new interview")
    public ResponseEntity<ApiResponse<InterviewResponse>> create(
            @Valid @RequestBody InterviewRequest request) {
        InterviewResponse response = interviewService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Interview scheduled successfully", response));
    }

    @GetMapping
    @Operation(summary = "List interviews with optional applicationId, result, search, and pagination")
    public ResponseEntity<ApiResponse<PagedResponse<InterviewResponse>>> getAll(
            @RequestParam(required = false) Long applicationId,
            @RequestParam(required = false) InterviewResult result,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "interviewDateTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "interviewDateTime";
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(direction, safeSort));

        PagedResponse<InterviewResponse> data = interviewService.getAll(applicationId, result, search, pageable);
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get interview details by ID")
    public ResponseEntity<ApiResponse<InterviewResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(interviewService.getById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing interview")
    public ResponseEntity<ApiResponse<InterviewResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody InterviewRequest request) {
        InterviewResponse updated = interviewService.update(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Interview updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an interview")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        interviewService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Interview deleted successfully", null));
    }
}
