package com.careertrack.service;

import com.careertrack.dto.analyzer.JdAnalyzeResponse;
import com.careertrack.entity.UserProfile;
import com.careertrack.mapper.ProfileMapper;
import com.careertrack.repository.UserProfileRepository;
import com.careertrack.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class JdAnalyzerService {

    private static final List<String> SKILL_TAXONOMY = List.of(
            "Java", "Spring Boot", "Spring Security", "Spring Data JPA", "Hibernate",
            "Python", "Django", "Flask", "FastAPI",
            "JavaScript", "TypeScript", "React", "Next.js", "Angular", "Vue.js",
            "Node.js", "Express", "HTML", "CSS", "Tailwind CSS",
            "PostgreSQL", "MySQL", "MongoDB", "Redis", "SQL", "NoSQL",
            "REST API", "GraphQL", "Microservices", "JWT", "OAuth2",
            "Docker", "Kubernetes", "AWS", "Azure", "GCP",
            "Git", "GitHub", "CI/CD", "Maven", "Gradle", "Linux",
            "JUnit", "Mockito", "Jest", "Cypress",
            "Data Structures", "Algorithms", "System Design", "OOP",
            "C++", "C#", ".NET", "Go", "Kafka", "RabbitMQ", "Flyway", "Swagger"
    );

    private final UserProfileRepository userProfileRepository;
    private final ProfileMapper profileMapper;

    @Transactional(readOnly = true)
    public JdAnalyzeResponse analyze(String jobDescription) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<String> userSkills = userProfileRepository.findByUserId(userId)
                .map(UserProfile::getTechnicalSkills)
                .map(profileMapper::parseSkills)
                .orElse(Collections.emptyList());

        Set<String> normalizedUserSkills = new HashSet<>();
        for (String s : userSkills) {
            normalizedUserSkills.add(s.toLowerCase(Locale.ENGLISH));
        }

        String text = jobDescription == null ? "" : jobDescription;
        List<String> extracted = new ArrayList<>();
        for (String skill : SKILL_TAXONOMY) {
            if (containsSkill(text, skill)) {
                extracted.add(skill);
            }
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String skill : extracted) {
            if (normalizedUserSkills.contains(skill.toLowerCase(Locale.ENGLISH))) {
                matched.add(skill);
            } else {
                missing.add(skill);
            }
        }

        int matchPct = extracted.isEmpty() ? 0 : (int) Math.round((matched.size() * 100.0) / extracted.size());

        return JdAnalyzeResponse.builder()
                .extractedSkills(extracted)
                .matchedSkills(matched)
                .missingSkills(missing)
                .matchPercentage(matchPct)
                .methodologyNote("Keyword-based extraction against a software engineering skill dictionary compared with your saved profile skills.")
                .build();
    }

    private boolean containsSkill(String text, String skill) {
        String escaped = Pattern.quote(skill);
        String regex = "(?i)(?<![A-Za-z0-9])" + escaped + "(?![A-Za-z0-9])";
        return Pattern.compile(regex).matcher(text).find();
    }
}
