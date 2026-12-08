package com.careertrack.repository;

import com.careertrack.entity.JobApplication;
import com.careertrack.entity.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    List<JobApplication> findByUserId(Long userId);

    List<JobApplication> findTop5ByUserIdOrderByUpdatedAtDesc(Long userId);

    long countByUserId(Long userId);

    long countByCompanyIdAndUserId(Long companyId, Long userId);

    @Modifying
    @Query("UPDATE JobApplication a SET a.company = NULL WHERE a.company.id = :companyId AND a.user.id = :userId")
    void detachCompany(@Param("companyId") Long companyId, @Param("userId") Long userId);

    @Query("""
        SELECT a FROM JobApplication a
        WHERE a.user.id = :userId
          AND (:status IS NULL OR a.status = :status)
          AND (:search IS NULL OR :search = ''
               OR LOWER(a.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(a.jobTitle) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(COALESCE(a.jobLocation, '')) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<JobApplication> searchApplications(@Param("userId") Long userId,
                                              @Param("status") ApplicationStatus status,
                                              @Param("search") String search,
                                              Pageable pageable);
}
