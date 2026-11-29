package com.recruitcrm.candidates.repository;

import com.recruitcrm.candidates.domain.Candidate;
import com.recruitcrm.candidates.domain.CandidateStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.jpa.domain.Specification;

public final class CandidateSpecification {

    private CandidateSpecification() {
    }

    public static Specification<Candidate> withFilters(
            String query,
            CandidateStatus status,
            String location,
            Integer minExperience,
            Integer maxExperience,
            Set<String> requiredSkills) {
        return (root, criteriaQuery, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            criteriaQuery.distinct(true);

            if (query != null && !query.isBlank()) {
                String pattern = likePattern(query);
                Join<Candidate, String> skillJoin = root.join("skills", JoinType.LEFT);
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("firstName")), pattern),
                        builder.like(builder.lower(root.get("lastName")), pattern),
                        builder.like(builder.lower(root.get("email")), pattern),
                        builder.like(builder.lower(root.get("currentTitle")), pattern),
                        builder.like(builder.lower(skillJoin), pattern)));
            }

            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }

            if (location != null && !location.isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("location")), likePattern(location)));
            }

            if (minExperience != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("yearsOfExperience"), minExperience));
            }
            if (maxExperience != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("yearsOfExperience"), maxExperience));
            }

            if (requiredSkills != null) {
                for (String skill : requiredSkills) {
                    if (skill != null && !skill.isBlank()) {
                        Join<Candidate, String> skillJoin = root.join("skills", JoinType.INNER);
                        predicates.add(builder.equal(
                                builder.lower(skillJoin), skill.trim().toLowerCase(Locale.ROOT)));
                    }
                }
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String likePattern(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
