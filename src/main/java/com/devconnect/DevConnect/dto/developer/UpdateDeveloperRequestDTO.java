package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of PUT /api/v1/developers/{id}: a full replacement of the editable profile.
 *
 * Contract:
 *  - name, email, phoneNumber, bio and yearsOfExperience are required (same as create).
 *  - Optional fields that are omitted or null are CLEARED: city, githubUrl and linkedinUrl
 *    become null and an omitted skills list removes every skill.
 *  - id, createdAt and updatedAt cannot be set by the client.
 *
 * The fields match CreateDeveloperRequestDTO today, but the class is kept separate because
 * the two operations have different meanings (create vs. replace) and evolve independently.
 */
public class UpdateDeveloperRequestDTO {

    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address")
    private String email;

    @NotBlank(message = "Phone Number is required and must not be blank")
    @Pattern(regexp = DeveloperFieldRules.PHONE_REGEX, message = DeveloperFieldRules.PHONE_MESSAGE)
    private String phoneNumber;

    @NotBlank(message = "Bio is required and must not be blank")
    @Size(max = 255, message = "Bio must not exceed 255 characters")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @NotNull(message = "Years of experience is required")
    @DecimalMin(value = "0.0", message = "Years of experience cannot be negative")
    @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Pattern(regexp = DeveloperFieldRules.GITHUB_URL_REGEX, message = DeveloperFieldRules.GITHUB_URL_MESSAGE)
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedinUrl;

    private List<String> skills;

    public UpdateDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}
