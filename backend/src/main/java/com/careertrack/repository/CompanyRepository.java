package com.careertrack.repository;

import com.careertrack.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByIdAndUserId(Long id, Long userId);

    List<Company> findByUserIdOrderByNameAsc(Long userId);

    @Query("""
        SELECT c FROM Company c
        WHERE c.user.id = :userId
          AND (:search IS NULL OR :search = ''
               OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(COALESCE(c.industry, '')) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(COALESCE(c.location, '')) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Company> searchByUserId(@Param("userId") Long userId,
                                 @Param("search") String search,
                                 Pageable pageable);
}
