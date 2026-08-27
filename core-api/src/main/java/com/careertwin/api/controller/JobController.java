package com.careertwin.api.controller;

import com.careertwin.api.dto.job.CounterfactualRequest;
import com.careertwin.api.dto.job.CounterfactualResponse;
import com.careertwin.api.dto.job.CreateJobRequest;
import com.careertwin.api.dto.job.JobMatchScoreResponse;
import com.careertwin.api.dto.job.TargetJobResponse;
import com.careertwin.api.security.CurrentUser;
import com.careertwin.api.service.JobService;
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
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<TargetJobResponse> createTargetJob(@Valid @RequestBody CreateJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createTargetJob(CurrentUser.id(), request));
    }

    @GetMapping
    public List<TargetJobResponse> listTargetJobs() {
        return jobService.listTargetJobs(CurrentUser.id());
    }

    @GetMapping("/{id}/score")
    public JobMatchScoreResponse getScore(@PathVariable UUID id) {
        return jobService.getOrComputeScore(CurrentUser.id(), id);
    }

    @PostMapping("/{id}/counterfactual")
    public CounterfactualResponse runCounterfactual(@PathVariable UUID id, @Valid @RequestBody CounterfactualRequest request) {
        return jobService.runCounterfactual(CurrentUser.id(), id, request);
    }
}
