package com.careertrack;

import com.careertrack.dto.application.JobApplicationRequest;
import com.careertrack.dto.auth.LoginRequest;
import com.careertrack.dto.auth.RegisterRequest;
import com.careertrack.dto.company.CompanyRequest;
import com.careertrack.dto.interview.InterviewRequest;
import com.careertrack.dto.profile.ProfileUpdateRequest;
import com.careertrack.entity.enums.ApplicationStatus;
import com.careertrack.entity.enums.InterviewType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CareerTrackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullEndToEndWorkflow_andUserIsolation() throws Exception {
        // 1. Unauthenticated request must return 401
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // 2. Register User A
        String tokenA = registerAndGetToken("User Alpha", "alpha@careertrack.test", "Password123");

        // 3. Register User B
        String tokenB = registerAndGetToken("User Beta", "beta@careertrack.test", "Password123");

        // 4. User A creates a company
        CompanyRequest companyReq = CompanyRequest.builder()
                .name("TechNova")
                .industry("Cloud")
                .location("Remote")
                .build();
        MvcResult companyResult = mockMvc.perform(post("/api/companies")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(companyReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("TechNova"))
                .andReturn();
        long companyId = objectMapper.readTree(companyResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 5. User A creates a job application linked to that company
        JobApplicationRequest appReq = JobApplicationRequest.builder()
                .companyId(companyId)
                .companyName("TechNova")
                .jobTitle("Software Engineer")
                .jobDescription("Requires Java, Spring Boot, PostgreSQL, and Docker.")
                .status(ApplicationStatus.APPLIED)
                .appliedDate(LocalDate.now())
                .build();
        MvcResult appResult = mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.jobTitle").value("Software Engineer"))
                .andReturn();
        long appId = objectMapper.readTree(appResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 6. User B CANNOT read, update, or delete User A's application (User Data Isolation)
        mockMvc.perform(get("/api/applications/" + appId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/applications/" + appId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // 7. User A schedules an interview
        InterviewRequest interviewReq = InterviewRequest.builder()
                .jobApplicationId(appId)
                .interviewDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(3))
                .interviewRound("Round 1 - Technical")
                .interviewType(InterviewType.TECHNICAL)
                .locationOrUrl("https://meet.example.com/room1")
                .build();
        mockMvc.perform(post("/api/interviews")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(interviewReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.interviewRound").value("Round 1 - Technical"));

        // 8. User A updates profile skills and runs JD Analyzer
        ProfileUpdateRequest profileReq = ProfileUpdateRequest.builder()
                .fullName("User Alpha")
                .email("alpha@careertrack.test")
                .technicalSkills(List.of("Java", "Spring Boot"))
                .targetJobRole("Java Developer")
                .build();
        mockMvc.perform(put("/api/profile")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.technicalSkills[0]").value("Java"));

        mockMvc.perform(post("/api/analyzer/analyze")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobDescription\": \"Looking for Java, Spring Boot, PostgreSQL, and Docker\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.matchPercentage").value(50));

        // 9. Dashboard stats reflect actual database records for User A
        mockMvc.perform(get("/api/dashboard/stats")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalApplications").value(1))
                .andExpect(jsonPath("$.data.interviewsScheduled").value(1));

        // 10. Login endpoint returns valid JWT
        LoginRequest loginReq = LoginRequest.builder()
                .email("alpha@careertrack.test")
                .password("Password123")
                .build();
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode loginJson = objectMapper.readTree(loginRes.getResponse().getContentAsString());
        assertThat(loginJson.path("data").path("accessToken").asText()).isNotBlank();
    }

    private String registerAndGetToken(String name, String email, String password) throws Exception {
        RegisterRequest req = RegisterRequest.builder()
                .fullName(name)
                .email(email)
                .password(password)
                .build();
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }
}
