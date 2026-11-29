package com.recruitcrm.candidates.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "candidates", indexes = {
        @Index(name = "idx_candidate_email", columnList = "email", unique = true),
        @Index(name = "idx_candidate_status", columnList = "status"),
        @Index(name = "idx_candidate_location", columnList = "location"),
        @Index(name = "idx_candidate_experience", columnList = "years_of_experience")
})
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(nullable = false, length = 120)
    private String currentTitle;

    @Column(nullable = false, name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(nullable = false, length = 100)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CandidateStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "candidate_skills", joinColumns = @JoinColumn(name = "candidate_id"))
    @Column(name = "skill", length = 50)
    private Set<String> skills = new HashSet<>();

    @Column(length = 2000)
    private String notes;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    protected Candidate() {
    }

    public Candidate(
            String firstName,
            String lastName,
            String email,
            String phone,
            String currentTitle,
            Integer yearsOfExperience,
            String location,
            CandidateStatus status,
            Set<String> skills,
            String notes) {
        update(firstName, lastName, email, phone, currentTitle, yearsOfExperience, location, status, skills, notes);
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (status == null) {
            status = CandidateStatus.NEW;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public void update(
            String firstName,
            String lastName,
            String email,
            String phone,
            String currentTitle,
            Integer yearsOfExperience,
            String location,
            CandidateStatus status,
            Set<String> skills,
            String notes) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.currentTitle = currentTitle;
        this.yearsOfExperience = yearsOfExperience;
        this.location = location;
        this.skills.clear();
        this.skills.addAll(skills);
        this.notes = notes;
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCurrentTitle() {
        return currentTitle;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public String getLocation() {
        return location;
    }

    public CandidateStatus getStatus() {
        return status;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
