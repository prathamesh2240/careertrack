package com.careertrack.controller;

import com.careertrack.dto.application.JobApplicationRequest;
import com.careertrack.dto.application.JobApplicationResponse;
import com.careertrack.dto.common.ApiResponse;
import com.careertrack.dto.common.PagedResponse;
import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.service.JobApplicationService;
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
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Job Applications", description = "CRUD, search, filter, and sorting for job applications")
public class JobApplicationController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "appliedDate", "createdAt", "updatedAt", "companyName", "jobTitle", "status", "applicationDeadline"
    );

    private final JobApplicationService jobApplicationService;

    @PostMapping
    @Operation(summary = "Create a new job application")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> create(
            @Valid @RequestBody JobApplicationRequest request) {
        JobApplicationResponse response = jobApplicationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application created successfully", response));
    }

    @GetMapping
    @Operation(summary = "List job applications with pagination, search, status filter, and sorting")
    public ResponseEntity<ApiResponse<PagedResponse<JobApplicationResponse>>> getAll(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "updatedAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(direction, safeSort));

        PagedResponse<JobApplicationResponse> result = jobApplicationService.getAll(status, search, pageable);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job application details by ID")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(jobApplicationService.getById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing job application")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationRequest request) {
        JobApplicationResponse updated = jobApplicationService.update(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Application updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a job application")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        jobApplicationService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Application deleted successfully", null));
    }
}
