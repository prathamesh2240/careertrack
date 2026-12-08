package com.careertrack.repository;

import com.careertrack.entity.Interview;
import com.careertrack.entity.enums.InterviewResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    Optional<Interview> findByIdAndUserId(Long id, Long userId);

    List<Interview> findByJobApplicationIdAndUserIdOrderByInterviewDateTimeAsc(Long applicationId, Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndResult(Long userId, InterviewResult result);

    long countByUserIdAndInterviewDateTimeAfterAndResult(Long userId, OffsetDateTime dateTime, InterviewResult result);

    @Query(value = """
        SELECT i FROM Interview i
        JOIN FETCH i.jobApplication a
        WHERE i.user.id = :userId
          AND (:applicationId IS NULL OR a.id = :applicationId)
          AND (:result IS NULL OR i.result = :result)
          AND (:search IS NULL OR :search = ''
               OR LOWER(a.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.jobTitle) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(i.interviewRound) LIKE LOWER(CONCAT('%', :search, '%')))
        """,
        countQuery = """
        SELECT COUNT(i) FROM Interview i
        JOIN i.jobApplication a
        WHERE i.user.id = :userId
          AND (:applicationId IS NULL OR a.id = :applicationId)
          AND (:result IS NULL OR i.result = :result)
          AND (:search IS NULL OR :search = ''
               OR LOWER(a.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.jobTitle) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(i.interviewRound) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Interview> searchInterviews(@Param("userId") Long userId,
                                     @Param("applicationId") Long applicationId,
                                     @Param("result") InterviewResult result,
                                     @Param("search") String search,
                                     Pageable pageable);

    @Query("""
        SELECT i FROM Interview i
        JOIN FETCH i.jobApplication a
        WHERE i.user.id = :userId
        ORDER BY i.interviewDateTime ASC
        """)
    List<Interview> findAllByUserIdWithApplication(@Param("userId") Long userId);
}
