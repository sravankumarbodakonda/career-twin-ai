package com.careertwin.api.repository;

import com.careertwin.api.entity.JobMatchScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JobMatchScoreRepository extends JpaRepository<JobMatchScore, UUID> {
    Optional<JobMatchScore> findFirstByTargetJobIdAndCounterfactualFalseOrderByCreatedAtDesc(UUID targetJobId);
}
