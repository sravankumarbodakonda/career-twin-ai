package com.careertwin.api.service;

import com.careertwin.api.dto.application.ApplicationPackageResponse;
import com.careertwin.api.dto.application.CreateApplicationPackageRequest;
import com.careertwin.api.entity.ApplicationPackage;
import com.careertwin.api.entity.ResumeVersion;
import com.careertwin.api.entity.TargetJob;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.ApplicationStatus;
import com.careertwin.api.entity.enums.AuditActor;
import com.careertwin.api.exception.ResourceNotFoundException;
import com.careertwin.api.repository.ApplicationPackageRepository;
import com.careertwin.api.repository.ResumeVersionRepository;
import com.careertwin.api.repository.TargetJobRepository;
import com.careertwin.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * career-twin-ai never automatically submits an application to any external job board or
 * ATS. This service's only job is to move a package between pending_approval, approved,
 * and rejected — there is deliberately no "submitted" state or outbound integration here.
 */
@Service
@RequiredArgsConstructor
public class ApplicationPackageService {

    private final ApplicationPackageRepository applicationPackageRepository;
    private final TargetJobRepository targetJobRepository;
    private final ResumeVersionRepository resumeVersionRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public ApplicationPackageResponse create(UUID userId, CreateApplicationPackageRequest request) {
        User user = userRepository.getReferenceById(userId);
        TargetJob job = targetJobRepository.findByIdAndUserId(request.targetJobId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Target job not found"));
        ResumeVersion resumeVersion = resumeVersionRepository.findById(request.resumeVersionId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume version not found"));

        ApplicationPackage pkg = new ApplicationPackage();
        pkg.setUser(user);
        pkg.setTargetJob(job);
        pkg.setResumeVersion(resumeVersion);
        pkg.setStatus(ApplicationStatus.PENDING_APPROVAL);
        pkg = applicationPackageRepository.saveAndFlush(pkg);

        auditLogService.record(userId, AuditActor.USER, "APPLICATION_PACKAGE_QUEUED", "ApplicationPackage", pkg.getId(), null);
        return toResponse(pkg);
    }

    public List<ApplicationPackageResponse> list(UUID userId) {
        return applicationPackageRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ApplicationPackageResponse approve(UUID userId, UUID packageId) {
        return decide(userId, packageId, ApplicationStatus.APPROVED, "APPLICATION_PACKAGE_APPROVED");
    }

    @Transactional
    public ApplicationPackageResponse reject(UUID userId, UUID packageId) {
        return decide(userId, packageId, ApplicationStatus.REJECTED, "APPLICATION_PACKAGE_REJECTED");
    }

    private ApplicationPackageResponse decide(UUID userId, UUID packageId, ApplicationStatus status, String actionType) {
        ApplicationPackage pkg = applicationPackageRepository.findByIdAndUserId(packageId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Application package not found"));

        pkg.setStatus(status);
        pkg.setReviewedBy(userRepository.getReferenceById(userId));
        pkg.setReviewedAt(OffsetDateTime.now());

        auditLogService.record(userId, AuditActor.USER, actionType, "ApplicationPackage", pkg.getId(),
                Map.of("status", status.name()));

        return toResponse(pkg);
    }

    private ApplicationPackageResponse toResponse(ApplicationPackage pkg) {
        return new ApplicationPackageResponse(
                pkg.getId(),
                pkg.getTargetJob().getId(),
                pkg.getResumeVersion().getId(),
                pkg.getStatus(),
                pkg.getReviewedBy() == null ? null : pkg.getReviewedBy().getId(),
                pkg.getReviewedAt(),
                pkg.getCreatedAt());
    }
}
