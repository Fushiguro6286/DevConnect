package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/**
 * What the API returns for a project, as a single object or as list elements.
 *
 * Related records are bounded: the owner and members are {id, name} summaries and
 * skills are plain names, so there is no nested entity graph and no recursion.
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String title;
    private String description;
    private ProjectStatus status;
    private DeveloperSummaryDTO owner;
    private List<String> skills;
    private List<ProjectMemberSummaryDTO> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** Must be called inside the service transaction (owner, skills and members are lazy). */
    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.projectId = project.getProjectId();
        response.title = project.getTitle();
        response.description = project.getDescription();
        response.status = project.getStatus();
        response.owner = DeveloperSummaryDTO.from(project.getOwner());

        response.skills = project.getTechStack().stream()
                .map(Skill::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        response.members = project.getMembers().stream()
                .map(ProjectMemberSummaryDTO::from)
                .sorted(Comparator
                        .comparing(ProjectMemberSummaryDTO::getRole)          // OWNER first
                        .thenComparing(ProjectMemberSummaryDTO::getDeveloperId))
                .toList();

        response.createdAt = micros(project.getCreatedAt());
        response.updatedAt = micros(project.getUpdatedAt());
        return response;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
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
