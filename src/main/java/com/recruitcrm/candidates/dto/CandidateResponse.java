package com.recruitcrm.candidates.dto;

import com.recruitcrm.candidates.domain.Candidate;
import com.recruitcrm.candidates.domain.CandidateStatus;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record CandidateResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String currentTitle,
        Integer yearsOfExperience,
        String location,
        CandidateStatus status,
        Set<String> skills,
        String notes,
        Instant createdAt,
        Instant updatedAt) {

    public static CandidateResponse from(Candidate candidate) {
        return new CandidateResponse(
                candidate.getId(),
                candidate.getFirstName(),
                candidate.getLastName(),
                candidate.getEmail(),
                candidate.getPhone(),
                candidate.getCurrentTitle(),
                candidate.getYearsOfExperience(),
                candidate.getLocation(),
                candidate.getStatus(),
                Set.copyOf(candidate.getSkills()),
                candidate.getNotes(),
                candidate.getCreatedAt(),
                candidate.getUpdatedAt());
    }
}
