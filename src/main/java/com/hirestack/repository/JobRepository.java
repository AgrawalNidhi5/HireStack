package com.hirestack.repository;

import com.hirestack.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    @Query("""
            SELECT j FROM Job j
            WHERE
                j.active = true
            AND (:keyword IS NULL OR
                    LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(j.company) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:location IS NULL OR
                    LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
            AND (:jobType IS NULL OR
                    LOWER(j.jobType) = LOWER(:jobType))
            ORDER BY j.createdAt DESC
            """)
    List<Job> searchJobs(
            @Param("keyword") String keyword,
            @Param("location") String location,
            @Param("jobType") String jobType
    );

    @Query("""
            SELECT j FROM Job j
            WHERE
                j.active = true
            AND (:keyword IS NULL OR
                    LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(j.company) LIKE LOWER(CONCAT('%', :keyword, '%'))
                    OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:location IS NULL OR
                    LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
            AND (:jobType IS NULL OR
                    LOWER(j.jobType) = LOWER(:jobType))
            ORDER BY j.createdAt DESC
            """)
    Page<Job> searchJobsPaged(
            @Param("keyword") String keyword,
            @Param("location") String location,
            @Param("jobType") String jobType,
            Pageable pageable
    );

    List<Job> findByActiveTrueOrderByCreatedAtDesc();

    Page<Job> findByActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    List<Job> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);

    long countByRecruiterId(Long recruiterId);

    long countByRecruiterIdAndActiveTrue(Long recruiterId);

    List<Job> findTop5ByActiveTrueOrderByCreatedAtDesc();

    List<Job> findTop5ByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);
}
