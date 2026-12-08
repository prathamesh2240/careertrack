package com.careertrack.service;

import com.careertrack.dto.common.PagedResponse;
import com.careertrack.dto.interview.InterviewRequest;
import com.careertrack.dto.interview.InterviewResponse;
import com.careertrack.entity.Interview;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import com.careertrack.entity.enums.InterviewResult;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.mapper.InterviewMapper;
import com.careertrack.repository.InterviewRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final InterviewMapper interviewMapper;

    @Transactional
    public InterviewResponse create(InterviewRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.getReferenceById(userId);
        JobApplication application = findOwnedApplication(request.getJobApplicationId(), userId);

        Interview interview = Interview.builder()
                .user(user)
                .build();
        interviewMapper.updateEntity(interview, request, application);

        Interview saved = interviewRepository.save(interview);
        return interviewMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<InterviewResponse> getAll(
            Long applicationId,
            InterviewResult result,
            String search,
            Pageable pageable) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<InterviewResponse> page = interviewRepository
                .searchInterviews(userId, applicationId, result, search, pageable)
                .map(interviewMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public InterviewResponse getById(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Interview interview = findOwnedInterview(id, userId);
        return interviewMapper.toResponse(interview);
    }

    @Transactional
    public InterviewResponse update(Long id, InterviewRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Interview interview = findOwnedInterview(id, userId);
        JobApplication application = findOwnedApplication(request.getJobApplicationId(), userId);

        interviewMapper.updateEntity(interview, request, application);
        Interview saved = interviewRepository.save(interview);
        return interviewMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Interview interview = findOwnedInterview(id, userId);
        interviewRepository.delete(interview);
    }

    private Interview findOwnedInterview(Long id, Long userId) {
        return interviewRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + id));
    }

    private JobApplication findOwnedApplication(Long applicationId, Long userId) {
        return jobApplicationRepository.findByIdAndUserId(applicationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found with id: " + applicationId));
    }
}
