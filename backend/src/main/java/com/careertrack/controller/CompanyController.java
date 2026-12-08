package com.careertrack.controller;

import com.careertrack.dto.common.ApiResponse;
import com.careertrack.dto.common.PagedResponse;
import com.careertrack.dto.company.CompanyRequest;
import com.careertrack.dto.company.CompanyResponse;
import com.careertrack.service.CompanyService;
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

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@Tag(name = "Companies", description = "Manage target companies and HR contact details")
public class CompanyController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "industry", "location", "createdAt");

    private final CompanyService companyService;

    @PostMapping
    @Operation(summary = "Create a new company record")
    public ResponseEntity<ApiResponse<CompanyResponse>> create(@Valid @RequestBody CompanyRequest request) {
        CompanyResponse created = companyService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Company created successfully", created));
    }

    @GetMapping
    @Operation(summary = "List companies with search and pagination")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyResponse>>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "name";
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(direction, safeSort));

        return ResponseEntity.ok(ApiResponse.ok(companyService.getAll(search, pageable)));
    }

    @GetMapping("/all")
    @Operation(summary = "List all user companies without pagination for dropdown selectors")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllSimple() {
        return ResponseEntity.ok(ApiResponse.ok(companyService.getAllSimple()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get company details by ID")
    public ResponseEntity<ApiResponse<CompanyResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(companyService.getById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a company record")
    public ResponseEntity<ApiResponse<CompanyResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request) {
        CompanyResponse updated = companyService.update(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Company updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a company record")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        companyService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Company deleted successfully", null));
    }
}
