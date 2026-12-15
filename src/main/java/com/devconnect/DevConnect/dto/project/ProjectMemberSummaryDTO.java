package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectMember;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * One member of a project: which developer, in what role, since when.
 * Holds only ids and plain values, never the Developer or Project entity.
 */
public class ProjectMemberSummaryDTO {

    private final Long developerId;
    private final String name;
    private final MemberRole role;
    private final LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO(Long developerId, String name, MemberRole role, LocalDateTime joinedAt) {
        this.developerId = developerId;
        this.name = name;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public static ProjectMemberSummaryDTO from(ProjectMember member) {
        return new ProjectMemberSummaryDTO(
                member.getDeveloper().getDeveloperId(),
                member.getDeveloper().getName(),
                member.getMemberRole(),
                micros(member.getJoinedAt()));
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getName() {
        return name;
    }

    public MemberRole getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    /** PostgreSQL keeps microseconds; truncating here makes POST and later GET responses match. */
    private static LocalDateTime micros(LocalDateTime time) {
        return time == null ? null : time.truncatedTo(ChronoUnit.MICROS);
    }
}
