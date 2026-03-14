package com.jobtracker.repository;

import com.jobtracker.entity.Application;
import com.jobtracker.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    @EntityGraph(attributePaths = {"job"})
    List<Application> findByUserIdOrderByAppliedDateDesc(Long userId);

    @EntityGraph(attributePaths = {"job"})
    Page<Application> findByUserIdOrderByAppliedDateDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"user", "job"})
    List<Application> findAllByOrderByAppliedDateDesc();

    @EntityGraph(attributePaths = {"user", "job"})
    Page<Application> findAllByOrderByAppliedDateDesc(Pageable pageable);

    long countByStatus(ApplicationStatus status);
}
