package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Duplicate rule: one developer cannot own two projects with the same title ───
    // Property path owner.developerId -> "OwnerDeveloperId" in the method name.

    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title,
                                                                      Long projectId);

    /**
     * Projects whose tech stack contains the given skill (case-insensitive).
     * DISTINCT: one row per project even when joined through a collection.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s" +
            " WHERE LOWER(s.name) = LOWER(:skillName)" +
            " ORDER BY p.projectId")
    List<Project> findProjectsBySkill(@Param("skillName") String skill);

    /**
     * Every project a developer is involved in: the projects they own (Project.owner)
     * plus the projects they are a member of (Project.members -> ProjectMember.developer).
     *
     * LEFT JOIN so projects with no extra members still match on the owner,
     * DISTINCT because the owner is also a member row and the join would repeat the project.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m" +
            " WHERE p.owner.developerId = :developerId" +
            " OR m.developer.developerId = :developerId" +
            " ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
