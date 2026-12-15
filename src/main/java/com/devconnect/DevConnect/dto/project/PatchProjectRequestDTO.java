package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PATCH /api/v1/projects/{id}: a partial update.
 *
 * Null handling (documented contract):
 *  - A field that is OMITTED or sent as explicit null is left UNCHANGED.
 *  - title and description are required on the entity, so a blank value is rejected with 400.
 *  - skills: [] removes all skills; a non-empty list replaces them.
 *  - memberIds: [] removes all non-owner members; a non-empty list replaces them.
 *  - Ownership cannot be changed through PATCH.
 */
public class PatchProjectRequestDTO {

    @Pattern(regexp = "(?s).*\\S.*", message = "Title must not be blank")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    private ProjectStatus status;

    private List<String> skills;

    private List<Long> memberIds;

    public PatchProjectRequestDTO() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
