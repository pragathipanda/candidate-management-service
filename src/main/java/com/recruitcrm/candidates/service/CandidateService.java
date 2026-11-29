package com.recruitcrm.candidates.service;

import com.recruitcrm.candidates.domain.Candidate;
import com.recruitcrm.candidates.domain.CandidateStatus;
import com.recruitcrm.candidates.dto.CandidateRequest;
import com.recruitcrm.candidates.dto.CandidateResponse;
import com.recruitcrm.candidates.exception.DuplicateResourceException;
import com.recruitcrm.candidates.exception.ResourceNotFoundException;
import com.recruitcrm.candidates.repository.CandidateRepository;
import com.recruitcrm.candidates.repository.CandidateSpecification;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Transactional
    public CandidateResponse createCandidate(CandidateRequest request) {
        String email = normalizeEmail(request.email());
        if (candidateRepository.existsByEmailIgnoreCase(email)) {
            throw duplicateEmail();
        }

        Candidate candidate = new Candidate(
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                normalizePhone(request.phone()),
                request.currentTitle().trim(),
                request.yearsOfExperience(),
                request.location().trim(),
                request.status() == null ? CandidateStatus.NEW : request.status(),
                normalizeSkills(request.skills()),
                request.notes());
        return save(candidate);
    }

    public CandidateResponse getCandidateById(UUID id) {
        return CandidateResponse.from(findCandidate(id));
    }

    public Page<CandidateResponse> searchCandidates(
            String query,
            CandidateStatus status,
            String location,
            Integer minExperience,
            Integer maxExperience,
            Set<String> skills,
            Pageable pageable) {
        if (minExperience != null && maxExperience != null && minExperience > maxExperience) {
            throw new IllegalArgumentException("minExperience cannot be greater than maxExperience");
        }
        return candidateRepository.findAll(
                        CandidateSpecification.withFilters(
                                query, status, location, minExperience, maxExperience, skills),
                        pageable)
                .map(CandidateResponse::from);
    }

    @Transactional
    public CandidateResponse updateCandidate(UUID id, CandidateRequest request) {
        Candidate candidate = findCandidate(id);
        String email = normalizeEmail(request.email());
        if (candidateRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw duplicateEmail();
        }

        candidate.update(
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                normalizePhone(request.phone()),
                request.currentTitle().trim(),
                request.yearsOfExperience(),
                request.location().trim(),
                request.status() == null ? CandidateStatus.NEW : request.status(),
                normalizeSkills(request.skills()),
                request.notes());
        return save(candidate);
    }

    @Transactional
    public void deleteCandidate(UUID id) {
        candidateRepository.delete(findCandidate(id));
    }

    private CandidateResponse save(Candidate candidate) {
        return CandidateResponse.from(candidateRepository.saveAndFlush(candidate));
    }

    private Candidate findCandidate(UUID id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        return phone == null || phone.isBlank() ? null : phone.trim();
    }

    private Set<String> normalizeSkills(Set<String> skills) {
        if (skills == null) {
            return Collections.emptySet();
        }
        return skills.stream()
                .map(skill -> skill.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private DuplicateResourceException duplicateEmail() {
        return new DuplicateResourceException("A candidate with this email already exists");
    }
}
