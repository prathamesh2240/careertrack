package com.careertrack.dto.company;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponse {
    private Long id;
    private String name;
    private String website;
    private String industry;
    private String location;
    private String hrContactName;
    private String hrContactEmail;
    private String hrContactPhone;
    private String notes;
    private long applicationCount;
    private Instant createdAt;
    private Instant updatedAt;
}
