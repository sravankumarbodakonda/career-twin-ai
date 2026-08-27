package com.careertwin.api.controller;

import com.careertwin.api.dto.resume.ResumeVersionResponse;
import com.careertwin.api.security.CurrentUser;
import com.careertwin.api.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/{jobId}/generate")
    public ResponseEntity<ResumeVersionResponse> generate(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.generateResumeVersion(CurrentUser.id(), jobId));
    }

    @GetMapping("/{jobId}/versions")
    public List<ResumeVersionResponse> listVersions(@PathVariable UUID jobId) {
        return resumeService.listVersions(CurrentUser.id(), jobId);
    }
}
