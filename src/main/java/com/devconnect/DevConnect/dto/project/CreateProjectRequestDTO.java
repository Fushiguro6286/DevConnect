package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of POST /api/v1/projects.
 *
 *  - ownerId must reference an existing developer. The owner is also stored as a
 *    project member with role OWNER.
 *  - status is optional and defaults to OPEN.
 *  - skills are skill names (resolved to Skill rows, created if new).
 *  - memberIds are optional developer ids, added as CONTRIBUTOR members. The owner's id
 *    and duplicate ids are ignored.
 *  - projectId, createdAt and updatedAt are server-controlled.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    private ProjectStatus status;

    @NotNull(message = "ownerId is required")
    private Long ownerId;

    private List<String> skills;

    private List<Long> memberIds;

    public CreateProjectRequestDTO() {}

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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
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
