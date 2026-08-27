package com.careertwin.api.controller;

import com.careertwin.api.dto.evidence.EvidenceItemResponse;
import com.careertwin.api.dto.evidence.EvidenceItemUpdateRequest;
import com.careertwin.api.dto.evidence.EvidenceSourceResponse;
import com.careertwin.api.dto.evidence.GithubEvidenceRequest;
import com.careertwin.api.security.CurrentUser;
import com.careertwin.api.service.EvidenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/evidence")
@RequiredArgsConstructor
public class EvidenceController {

    private final EvidenceService evidenceService;

    @PostMapping(value = "/resume", consumes = "multipart/form-data")
    public ResponseEntity<EvidenceSourceResponse> uploadResume(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(evidenceService.uploadResume(CurrentUser.id(), file));
    }

    @PostMapping("/github")
    public ResponseEntity<EvidenceSourceResponse> ingestGithub(@Valid @RequestBody GithubEvidenceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(evidenceService.ingestGithub(CurrentUser.id(), request.repoUrl()));
    }

    @PostMapping(value = "/certificate", consumes = "multipart/form-data")
    public ResponseEntity<EvidenceSourceResponse> uploadCertificate(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(evidenceService.uploadCertificate(CurrentUser.id(), file));
    }

    @GetMapping
    public List<EvidenceItemResponse> getEvidenceGraph() {
        return evidenceService.getEvidenceGraph(CurrentUser.id());
    }

    @PatchMapping("/{id}")
    public EvidenceItemResponse updateEvidenceItem(@PathVariable UUID id, @RequestBody EvidenceItemUpdateRequest request) {
        return evidenceService.updateEvidenceItem(CurrentUser.id(), id, request);
    }
}
