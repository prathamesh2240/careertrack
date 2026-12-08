package com.careertrack.dto.company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRequest {

    @NotBlank(message = "Company name is required")
    @Size(max = 150, message = "Company name must not exceed 150 characters")
    private String name;

    @Size(max = 255, message = "Website URL must not exceed 255 characters")
    private String website;

    @Size(max = 100, message = "Industry must not exceed 100 characters")
    private String industry;

    @Size(max = 150, message = "Location must not exceed 150 characters")
    private String location;

    @Size(max = 120, message = "HR contact name must not exceed 120 characters")
    private String hrContactName;

    @Email(message = "Please enter a valid HR contact email")
    @Size(max = 150, message = "HR contact email must not exceed 150 characters")
    private String hrContactEmail;

    @Size(max = 30, message = "HR contact phone must not exceed 30 characters")
    private String hrContactPhone;

    private String notes;
}
