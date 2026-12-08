package com.careertrack.mapper;

import com.careertrack.dto.profile.ProfileResponse;
import com.careertrack.entity.User;
import com.careertrack.entity.UserProfile;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProfileMapper {

    public ProfileResponse toResponse(User user, UserProfile profile) {
        return ProfileResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(profile != null ? profile.getPhoneNumber() : null)
                .education(profile != null ? profile.getEducation() : null)
                .technicalSkills(profile != null ? parseSkills(profile.getTechnicalSkills()) : Collections.emptyList())
                .targetJobRole(profile != null ? profile.getTargetJobRole() : null)
                .bio(profile != null ? profile.getBio() : null)
                .linkedinUrl(profile != null ? profile.getLinkedinUrl() : null)
                .githubUrl(profile != null ? profile.getGithubUrl() : null)
                .portfolioUrl(profile != null ? profile.getPortfolioUrl() : null)
                .updatedAt(profile != null ? profile.getUpdatedAt() : user.getUpdatedAt())
                .build();
    }

    public List<String> parseSkills(String rawSkills) {
        if (rawSkills == null || rawSkills.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(rawSkills.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    public String joinSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return null;
        }
        return skills.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .distinct()
                .collect(Collectors.joining(", "));
    }
}
