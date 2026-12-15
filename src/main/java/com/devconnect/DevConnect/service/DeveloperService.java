package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

/**
 * Developer use cases. DTOs in, DTOs out: entities never leave the service layer.
 *
 * Failures are reported with exceptions that carry an HTTP status:
 *  - ResourceNotFoundException  (404) for an unknown developer id
 *  - DuplicateResourceException (409) for an email/phone/GitHub/LinkedIn already in use
 */
public interface DeveloperService {

    /** All developers ordered by id; an empty list when there are none. */
    List<DeveloperResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperByID(Long developerId);

    /** Developers having the skill (case-insensitive); an empty list when none match. */
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    /** PUT: replaces every editable field. */
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    /** PATCH: changes only the fields present (non-null) in the request. */
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);
}
