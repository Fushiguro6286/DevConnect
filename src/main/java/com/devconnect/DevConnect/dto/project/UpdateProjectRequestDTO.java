package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PUT /api/v1/projects/{id}: a full replacement of the editable project fields.
 *
 * Differs from the create contract:
 *  - There is no ownerId: ownership is fixed at creation and cannot be changed by an update.
 *  - status is required (no default on a full replacement).
 *
 * Omitted or null skills / memberIds are treated as empty lists, so they clear every skill
 * and every non-owner member. The OWNER membership is never removed.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @NotNull(message = "Status is required (OPEN, IN_PROGRESS, COMPLETED or CANCELLED)")
    private ProjectStatus status;

    private List<String> skills;

    private List<Long> memberIds;

    public UpdateProjectRequestDTO() {}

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
