package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for projects. Same status conventions as DeveloperController:
 * 200 / 201 on success, 400 bad input, 404 unknown project or developer id,
 * 409 when the owner already has a project with that title.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // /api/v1/projects/search?skill=Java
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(@RequestParam String skill) {
        if (skill.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    // Projects owned by, or with membership of, the developer: /api/v1/projects/developers/1
    @GetMapping("/developers/{id}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(id));
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody CreateProjectRequestDTO request) {
        ProjectResponseDTO created = projectService.createProject(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getProjectId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long id,
                                                            @Valid @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }
}
