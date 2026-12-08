package com.careertrack.service;

import com.careertrack.dto.auth.AuthResponse;
import com.careertrack.dto.auth.LoginRequest;
import com.careertrack.dto.auth.RegisterRequest;
import com.careertrack.dto.auth.UserSummaryDto;
import com.careertrack.entity.User;
import com.careertrack.entity.UserProfile;
import com.careertrack.exception.DuplicateResourceException;
import com.careertrack.repository.UserProfileRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.security.CustomUserPrincipal;
import com.careertrack.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        User savedUser = userRepository.save(user);

        UserProfile profile = UserProfile.builder()
                .user(savedUser)
                .build();
        userProfileRepository.save(profile);

        CustomUserPrincipal principal = new CustomUserPrincipal(savedUser);
        String token = jwtService.generateToken(principal);

        return buildAuthResponse(token, savedUser, null);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalStateException("Authenticated user record missing"));
        String targetRole = userProfileRepository.findByUserId(user.getId())
                .map(UserProfile::getTargetJobRole)
                .orElse(null);

        String token = jwtService.generateToken(principal);
        return buildAuthResponse(token, user, targetRole);
    }

    private AuthResponse buildAuthResponse(String token, User user, String targetRole) {
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getExpirationMs())
                .user(UserSummaryDto.builder()
                        .id(user.getId())
                        .fullName(user.getFullName())
                        .email(user.getEmail())
                        .targetJobRole(targetRole)
                        .build())
                .build();
    }
}
