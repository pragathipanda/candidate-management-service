package com.recruitcrm.candidates;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitcrm.candidates.domain.CandidateStatus;
import com.recruitcrm.candidates.dto.CandidateRequest;
import com.recruitcrm.candidates.repository.CandidateRepository;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CandidateIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CandidateRepository candidateRepository;

    @BeforeEach
    void clearCandidates() {
        candidateRepository.deleteAll();
    }

    @Test
    void supportsCandidateLifecycle() throws Exception {
        CandidateRequest createRequest = request(
                "Ananya",
                "Sharma",
                "Ananya.Sharma@example.com",
                "Senior Backend Engineer",
                6,
                "Bengaluru",
                CandidateStatus.NEW,
                Set.of("Java", "Spring Boot", "PostgreSQL"),
                "Distributed systems background");

        MvcResult result = mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/candidates/")))
                .andExpect(jsonPath("$.email").value("ananya.sharma@example.com"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("java", "spring boot", "postgresql")))
                .andReturn();

        JsonNode created = objectMapper.readTree(result.getResponse().getContentAsString());
        UUID id = UUID.fromString(created.get("id").asText());

        mockMvc.perform(get("/api/v1/candidates/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ananya"));

        CandidateRequest updateRequest = request(
                "Ananya",
                "Sharma",
                "ananya.sharma@example.com",
                "Staff Backend Engineer",
                7,
                "Bengaluru",
                CandidateStatus.INTERVIEWING,
                Set.of("Java", "Spring Boot", "Kafka"),
                "Cleared technical round 1");
        mockMvc.perform(put("/api/v1/candidates/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INTERVIEWING"))
                .andExpect(jsonPath("$.currentTitle").value("Staff Backend Engineer"))
                .andExpect(jsonPath("$.yearsOfExperience").value(7));

        mockMvc.perform(delete("/api/v1/candidates/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/candidates/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchesWithCombinedCriteriaAndRequiresEveryRequestedSkill() throws Exception {
        seedCandidate("Rohan", "Verma", "rohan@example.com", "Java Developer", 5,
                "Bengaluru", CandidateStatus.SCREENING, Set.of("Java", "Docker"));
        seedCandidate("Meera", "Nair", "meera@example.com", "Frontend Engineer", 3,
                "Mumbai", CandidateStatus.NEW, Set.of("React", "TypeScript"));
        seedCandidate("Vikram", "Rao", "vikram@example.com", "Staff Java Architect", 10,
                "Bengaluru", CandidateStatus.INTERVIEWING, Set.of("Java", "Kubernetes", "Docker"));

        mockMvc.perform(get("/api/v1/candidates")
                        .param("location", "Bengaluru")
                        .param("minExperience", "4")
                        .param("skills", "Java", "Docker"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].firstName", containsInAnyOrder("Rohan", "Vikram")));

        mockMvc.perform(get("/api/v1/candidates")
                        .param("q", "Architect")
                        .param("status", "INTERVIEWING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("vikram@example.com"));

        mockMvc.perform(get("/api/v1/candidates").param("skills", "Java", "React"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void rejectsInvalidInputsAndDuplicateEmails() throws Exception {
        CandidateRequest invalidRequest = request(
                "", "Doe", "not-an-email", "", -2, "", null, Set.of(" "), null);
        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.yearsOfExperience").exists());

        seedCandidate("Jane", "Doe", "jane@example.com", "QA Engineer", 4,
                "Delhi", CandidateStatus.NEW, Set.of("Selenium"));
        CandidateRequest duplicateRequest = request(
                "Jane", "Smith", "JANE@example.com", "SDET", 5, "Pune",
                CandidateStatus.NEW, Set.of("Java"), null);
        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvertedExperienceRangeAndMalformedUuid() throws Exception {
        mockMvc.perform(get("/api/v1/candidates")
                        .param("minExperience", "8")
                        .param("maxExperience", "3"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/candidates/not-a-uuid"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/candidates/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void exposesOpenApiDocumentation() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Candidate Management API"))
                .andExpect(jsonPath("$.paths['/api/v1/candidates']").exists());
    }

    private void seedCandidate(
            String firstName,
            String lastName,
            String email,
            String title,
            int experience,
            String location,
            CandidateStatus status,
            Set<String> skills) throws Exception {
        CandidateRequest request = request(
                firstName, lastName, email, title, experience, location, status, skills, null);
        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    private CandidateRequest request(
            String firstName,
            String lastName,
            String email,
            String title,
            Integer experience,
            String location,
            CandidateStatus status,
            Set<String> skills,
            String notes) {
        return new CandidateRequest(
                firstName, lastName, email, null, title, experience, location, status, skills, notes);
    }
}
