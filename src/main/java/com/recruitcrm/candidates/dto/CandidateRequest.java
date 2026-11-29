package com.recruitcrm.candidates.dto;

import com.recruitcrm.candidates.domain.CandidateStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record CandidateRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must be under 100 characters")
        String firstName,
        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must be under 100 characters")
        String lastName,
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must be under 150 characters")
        String email,
        @Pattern(regexp = "^$|^[+]?[0-9\\-\\s()]{7,25}$", message = "Invalid phone format")
        String phone,
        @NotBlank(message = "Current title is required")
        @Size(max = 120, message = "Current title must be under 120 characters")
        String currentTitle,
        @NotNull(message = "Years of experience is required")
        @Min(value = 0, message = "Experience cannot be negative")
        @Max(value = 60, message = "Experience cannot exceed 60 years")
        Integer yearsOfExperience,
        @NotBlank(message = "Location is required")
        @Size(max = 100, message = "Location must be under 100 characters")
        String location,
        CandidateStatus status,
        Set<@NotBlank(message = "Skill cannot be blank") @Size(max = 50) String> skills,
        @Size(max = 2000, message = "Notes must be under 2000 characters")
        String notes) {
}
