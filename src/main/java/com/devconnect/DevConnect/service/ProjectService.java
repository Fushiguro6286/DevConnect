package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

/**
 * Project use cases. DTOs in, DTOs out.
 *
 *  - ResourceNotFoundException  (404): unknown project id, or an unknown developer id
 *    in ownerId / memberIds / the projects-by-developer lookup
 *  - DuplicateResourceException (409): the owner already has a project with that title
 */
public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long projectId);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /** Projects the developer owns or is a member of. 404 if the developer does not exist. */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request);
}
