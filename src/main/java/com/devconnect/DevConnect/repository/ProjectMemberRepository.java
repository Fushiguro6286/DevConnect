package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Used to delete a membership when PUT/PATCH removes a developer from a project.
 * Project.members has cascade ALL but no orphanRemoval, so removing the row from the
 * collection alone would not delete it.
 */
@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {
}
