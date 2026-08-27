package com.careertwin.api.controller;

import com.careertwin.api.dto.application.ApplicationPackageResponse;
import com.careertwin.api.dto.application.CreateApplicationPackageRequest;
import com.careertwin.api.security.CurrentUser;
import com.careertwin.api.service.ApplicationPackageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationPackageService applicationPackageService;

    @PostMapping
    public ResponseEntity<ApplicationPackageResponse> create(@Valid @RequestBody CreateApplicationPackageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationPackageService.create(CurrentUser.id(), request));
    }

    @GetMapping
    public List<ApplicationPackageResponse> list() {
        return applicationPackageService.list(CurrentUser.id());
    }

    @PostMapping("/{id}/approve")
    public ApplicationPackageResponse approve(@PathVariable UUID id) {
        return applicationPackageService.approve(CurrentUser.id(), id);
    }

    @PostMapping("/{id}/reject")
    public ApplicationPackageResponse reject(@PathVariable UUID id) {
        return applicationPackageService.reject(CurrentUser.id(), id);
    }
}
