package com.recruitcrm.candidates.controller;

import com.recruitcrm.candidates.domain.CandidateStatus;
import com.recruitcrm.candidates.dto.CandidateRequest;
import com.recruitcrm.candidates.dto.CandidateResponse;
import com.recruitcrm.candidates.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/candidates")
@Tag(name = "Candidates", description = "Candidate profile management")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping
    @Operation(summary = "Create a candidate")
    public ResponseEntity<CandidateResponse> create(@Valid @RequestBody CandidateRequest request) {
        CandidateResponse created = candidateService.createCandidate(request);
        return ResponseEntity.created(URI.create("/api/v1/candidates/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve a candidate")
    public CandidateResponse getById(@PathVariable UUID id) {
        return candidateService.getCandidateById(id);
    }

    @GetMapping
    @Operation(summary = "Search and filter candidates")
    public Page<CandidateResponse> findAll(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CandidateStatus status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Integer maxExperience,
            @RequestParam(required = false) Set<String> skills,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return candidateService.searchCandidates(
                q, status, location, minExperience, maxExperience, skills, pageable);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a candidate")
    public CandidateResponse update(
            @PathVariable UUID id, @Valid @RequestBody CandidateRequest request) {
        return candidateService.updateCandidate(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a candidate")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }
}
