package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMemberRepository projectMemberRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.skillService = skillService;
    }

    // ─── Reads ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponses(projectRepository.findAll(Sort.by("projectId")));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectResponseDTO.from(findProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponses(projectRepository.findProjectsBySkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // Distinguish "developer has no projects" (200 []) from "no such developer" (404).
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", developerId);
        }
        return toResponses(projectRepository.findProjectsByDeveloperId(developerId));
    }

    // ─── Writes ───────────────────────────────────────────────────

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        // Resolve the related id through its repository before assigning the relationship.
        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner developer", request.getOwnerId()));

        String title = request.getTitle().trim();
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getDeveloperId() + " already owns a project titled '" + title + "'");
        }

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(request.getDescription().trim());
        project.setStatus(request.getStatus() == null ? ProjectStatus.OPEN : request.getStatus());
        project.setOwner(owner);
        project.setTechStack(skillService.resolveSkills(request.getSkills()));

        // The owner is always a member with role OWNER.
        project.addMember(newMember(owner, MemberRole.OWNER));
        for (Developer member : resolveMembers(request.getMemberIds(), owner.getDeveloperId())) {
            project.addMember(newMember(member, MemberRole.CONTRIBUTOR));
        }

        // cascade = ALL on Project.members saves the ProjectMember rows too.
        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = findProject(projectId);

        String title = request.getTitle().trim();
        checkTitleUniqueForUpdate(project, title);

        // Full replacement of the editable fields. projectId, owner and createdAt are kept.
        project.setTitle(title);
        project.setDescription(request.getDescription().trim());
        project.setStatus(request.getStatus());
        project.setTechStack(skillService.resolveSkills(request.getSkills()));
        syncMembers(project, request.getMemberIds() == null ? List.of() : request.getMemberIds());
        project.touch();

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = findProject(projectId);

        // null = "not sent" = keep the current value.
        if (request.getTitle() != null) {
            String title = request.getTitle().trim();
            checkTitleUniqueForUpdate(project, title);
            project.setTitle(title);
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription().trim());
        }
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }
        if (request.getSkills() != null) {
            project.setTechStack(skillService.resolveSkills(request.getSkills()));
        }
        if (request.getMemberIds() != null) {
            syncMembers(project, request.getMemberIds());
        }
        project.touch();

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
    }

    private static List<ProjectResponseDTO> toResponses(List<Project> projects) {
        return projects.stream().map(ProjectResponseDTO::from).toList();
    }

    private void checkTitleUniqueForUpdate(Project project, String title) {
        Long ownerId = project.getOwner().getDeveloperId();
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(
                ownerId, title, project.getProjectId())) {
            throw new DuplicateResourceException(
                    "Developer " + ownerId + " already owns a project titled '" + title + "'");
        }
    }

    private static ProjectMember newMember(Developer developer, MemberRole role) {
        ProjectMember member = new ProjectMember();
        member.setDeveloper(developer);
        member.setMemberRole(role);
        return member;
    }

    /**
     * Loads the developers for the given ids (duplicates, nulls and the owner's id ignored).
     * Throws 404 listing every id that does not exist.
     */
    private List<Developer> resolveMembers(List<Long> memberIds, Long ownerId) {
        if (memberIds == null || memberIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> ids = memberIds.stream()
                .filter(Objects::nonNull)
                .filter(id -> !id.equals(ownerId))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<Developer> found = developerRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            Set<Long> foundIds = found.stream().map(Developer::getDeveloperId).collect(Collectors.toSet());
            List<Long> missing = ids.stream().filter(id -> !foundIds.contains(id)).toList();
            throw new ResourceNotFoundException("Developer(s) not found with id(s) " + missing);
        }
        return found;
    }

    /**
     * Makes the non-owner members exactly the given developer ids.
     * Existing members that stay keep their role and joinedAt; new ones join as CONTRIBUTOR;
     * the rest are deleted. The OWNER membership is never removed.
     */
    private void syncMembers(Project project, List<Long> memberIds) {
        Long ownerId = project.getOwner().getDeveloperId();
        List<Developer> wanted = resolveMembers(memberIds, ownerId);
        Set<Long> wantedIds = wanted.stream().map(Developer::getDeveloperId).collect(Collectors.toSet());

        Set<Long> currentIds = new LinkedHashSet<>();
        for (ProjectMember member : new ArrayList<>(project.getMembers())) {
            Long developerId = member.getDeveloper().getDeveloperId();
            if (member.getMemberRole() != MemberRole.OWNER && !wantedIds.contains(developerId)) {
                project.getMembers().remove(member);
                projectMemberRepository.delete(member);
            } else {
                currentIds.add(developerId);
            }
        }

        for (Developer developer : wanted) {
            if (!currentIds.contains(developer.getDeveloperId())) {
                project.addMember(newMember(developer, MemberRole.CONTRIBUTOR));
            }
        }
    }
}
