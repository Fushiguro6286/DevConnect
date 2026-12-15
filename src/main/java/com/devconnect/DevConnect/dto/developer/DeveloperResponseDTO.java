package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * What the API returns for a developer, as a single object or as list elements.
 *
 * Skills are flattened to their names, and the project relationships
 * (ownedProjects / enrolledProjects) are deliberately left out so the JSON
 * can never recurse back into Project -> Developer -> Project ...
 * Use GET /api/v1/projects/developers/{id} to get a developer's projects.
 */
public class DeveloperResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String city;
    private String bio;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedinUrl;
    private List<String> skills;    // Flattened from List<Skill>: the client gets names only
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Creates a {@link DeveloperResponseDTO} from a {@link Developer} entity.
     * Must be called inside the service transaction, because skills are lazily loaded.
     */
    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.id = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.city = developer.getCity();
        response.bio = developer.getBio();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.githubUrl = developer.getGithubInURL();
        response.linkedinUrl = developer.getLinkedInURL();

        response.skills = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream()
                    .map(Skill::getName)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();

        response.createdAt = micros(developer.getCreatedAt());
        response.updatedAt = micros(developer.getUpdatedAt());
        return response;
    }

    // Getters are required: Jackson serialises through them.

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCity() {
        return city;
    }

    public String getBio() {
        return bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** PostgreSQL keeps microseconds; truncating here makes POST and later GET responses match. */
    private static LocalDateTime micros(LocalDateTime time) {
        return time == null ? null : time.truncatedTo(ChronoUnit.MICROS);
    }
}
