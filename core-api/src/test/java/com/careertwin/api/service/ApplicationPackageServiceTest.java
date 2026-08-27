package com.careertwin.api.service;

import com.careertwin.api.dto.application.ApplicationPackageResponse;
import com.careertwin.api.entity.ApplicationPackage;
import com.careertwin.api.entity.enums.ApplicationStatus;
import com.careertwin.api.exception.ResourceNotFoundException;
import com.careertwin.api.repository.ApplicationPackageRepository;
import com.careertwin.api.repository.ResumeVersionRepository;
import com.careertwin.api.repository.TargetJobRepository;
import com.careertwin.api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationPackageServiceTest {

    @Mock
    private ApplicationPackageRepository applicationPackageRepository;
    @Mock
    private TargetJobRepository targetJobRepository;
    @Mock
    private ResumeVersionRepository resumeVersionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private ApplicationPackageService applicationPackageService;

    @Test
    void approve_transitionsPendingPackageToApproved() {
        UUID userId = UUID.randomUUID();
        UUID packageId = UUID.randomUUID();
        ApplicationPackage pkg = ApplicationPackage.builder()
                .status(ApplicationStatus.PENDING_APPROVAL)
                .targetJob(com.careertwin.api.entity.TargetJob.builder().build())
                .resumeVersion(com.careertwin.api.entity.ResumeVersion.builder().build())
                .build();
        pkg.setId(packageId);

        when(applicationPackageRepository.findByIdAndUserId(packageId, userId)).thenReturn(Optional.of(pkg));
        when(userRepository.getReferenceById(userId)).thenReturn(com.careertwin.api.entity.User.builder().build());

        ApplicationPackageResponse response = applicationPackageService.approve(userId, packageId);

        assertThat(response.status()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(pkg.getReviewedAt()).isNotNull();
    }

    @Test
    void reject_transitionsPendingPackageToRejected() {
        UUID userId = UUID.randomUUID();
        UUID packageId = UUID.randomUUID();
        ApplicationPackage pkg = ApplicationPackage.builder()
                .status(ApplicationStatus.PENDING_APPROVAL)
                .targetJob(com.careertwin.api.entity.TargetJob.builder().build())
                .resumeVersion(com.careertwin.api.entity.ResumeVersion.builder().build())
                .build();
        pkg.setId(packageId);

        when(applicationPackageRepository.findByIdAndUserId(packageId, userId)).thenReturn(Optional.of(pkg));
        when(userRepository.getReferenceById(userId)).thenReturn(com.careertwin.api.entity.User.builder().build());

        ApplicationPackageResponse response = applicationPackageService.reject(userId, packageId);

        assertThat(response.status()).isEqualTo(ApplicationStatus.REJECTED);
    }

    @Test
    void approve_rejectsUnknownPackage() {
        UUID userId = UUID.randomUUID();
        UUID packageId = UUID.randomUUID();
        when(applicationPackageRepository.findByIdAndUserId(packageId, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> applicationPackageService.approve(userId, packageId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
