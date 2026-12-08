package com.careertrack.service;

import com.careertrack.dto.profile.ProfileResponse;
import com.careertrack.dto.profile.ProfileUpdateRequest;
import com.careertrack.entity.User;
import com.careertrack.entity.UserProfile;
import com.careertrack.exception.DuplicateResourceException;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.mapper.ProfileMapper;
import com.careertrack.repository.UserProfileRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final ProfileMapper profileMapper;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);
        return profileMapper.toResponse(user, profile);
    }

    @Transactional
    public ProfileResponse updateProfile(ProfileUpdateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String newEmail = request.getEmail().trim().toLowerCase();
        if (!newEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException("This email is already in use by another account");
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(newEmail);
        userRepository.save(user);

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> UserProfile.builder().user(user).build());

        profile.setPhoneNumber(trimOrNull(request.getPhoneNumber()));
        profile.setEducation(trimOrNull(request.getEducation()));
        profile.setTechnicalSkills(profileMapper.joinSkills(request.getTechnicalSkills()));
        profile.setTargetJobRole(trimOrNull(request.getTargetJobRole()));
        profile.setBio(trimOrNull(request.getBio()));
        profile.setLinkedinUrl(trimOrNull(request.getLinkedinUrl()));
        profile.setGithubUrl(trimOrNull(request.getGithubUrl()));
        profile.setPortfolioUrl(trimOrNull(request.getPortfolioUrl()));

        UserProfile savedProfile = userProfileRepository.save(profile);
        return profileMapper.toResponse(user, savedProfile);
    }

    private String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
