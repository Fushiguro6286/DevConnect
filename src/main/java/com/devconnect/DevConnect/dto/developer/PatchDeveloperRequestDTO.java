package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of PATCH /api/v1/developers/{id}: a partial update.
 *
 * Null handling (documented contract):
 *  - A field that is OMITTED or sent as explicit null is left UNCHANGED.
 *    (JSON null and "missing" are treated the same, so null can never wipe data by accident.)
 *  - Required fields (name, email, phoneNumber, bio, yearsOfExperience) cannot be cleared:
 *    a blank value is rejected with 400.
 *  - Optional text fields (city, githubUrl, linkedinUrl) are cleared by sending "".
 *  - skills: send [] to remove all skills; a non-empty list replaces the current skills.
 */
public class PatchDeveloperRequestDTO {

    @Pattern(regexp = DeveloperFieldRules.NOT_BLANK_REGEX, message = "Name must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Pattern(regexp = DeveloperFieldRules.NOT_BLANK_REGEX, message = "Email must not be blank")
    @Email(message = "Email must be a valid email address")
    private String email;

    @Pattern(regexp = DeveloperFieldRules.PHONE_REGEX, message = DeveloperFieldRules.PHONE_MESSAGE)
    private String phoneNumber;

    @Pattern(regexp = DeveloperFieldRules.NOT_BLANK_REGEX, message = "Bio must not be blank")
    @Size(max = 255, message = "Bio must not exceed 255 characters")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @DecimalMin(value = "0.0", message = "Years of experience cannot be negative")
    @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Pattern(regexp = DeveloperFieldRules.GITHUB_URL_OR_EMPTY_REGEX,
            message = DeveloperFieldRules.GITHUB_URL_MESSAGE + " (or \"\" to clear it)")
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedinUrl;

    private List<String> skills;

    public PatchDeveloperRequestDTO() {}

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
