package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    // ─── Reads ────────────────────────────────────────────────────
    // readOnly transactions keep the session open while lazy skills are mapped to DTOs.

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("developerId")).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloper(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    // ─── Writes ───────────────────────────────────────────────────

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        String email = trimToNull(request.getEmail());
        String phone = trimToNull(request.getPhoneNumber());
        String github = trimToNull(request.getGithubUrl());
        String linkedin = trimToNull(request.getLinkedinUrl());

        // Duplicate checks on every unique column, so the client gets 409 with a clear
        // message instead of a 500 from the database constraint.
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email " + email + " is already registered");
        }
        if (developerRepository.existsByPhoneNumber(phone)) {
            throw new DuplicateResourceException("Phone number " + phone + " is already registered");
        }
        if (github != null && developerRepository.existsByGithubInURL(github)) {
            throw new DuplicateResourceException("GitHub URL " + github + " is already registered");
        }
        if (linkedin != null && developerRepository.existsByLinkedInURL(linkedin)) {
            throw new DuplicateResourceException("LinkedIn URL " + linkedin + " is already registered");
        }

        // DTO -> new entity. id, createdAt and updatedAt are left to JPA / @PrePersist.
        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(request.getBio().trim());
        developer.setCity(trimToNull(request.getCity()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(github);
        developer.setLinkedInURL(linkedin);
        developer.setSkills(skillService.resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        String email = trimToNull(request.getEmail());
        String phone = trimToNull(request.getPhoneNumber());
        String github = trimToNull(request.getGithubUrl());
        String linkedin = trimToNull(request.getLinkedinUrl());
        checkUniqueForUpdate(developerId, email, phone, github, linkedin);

        // Full replacement: every editable field is overwritten; optional ones may become null.
        // The id and createdAt are never touched (createdAt is also updatable = false).
        developer.setName(request.getName().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(request.getBio().trim());
        developer.setCity(trimToNull(request.getCity()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(github);
        developer.setLinkedInURL(linkedin);
        developer.setSkills(skillService.resolveSkills(request.getSkills()));
        // Server-managed: also covers a skills-only change, which would not fire @PreUpdate.
        developer.setUpdatedAt(LocalDateTime.now());

        // saveAndFlush runs the UPDATE now, so @PreUpdate has set updatedAt before mapping.
        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        // null = "not sent" = keep the current value; "" clears an optional text field.
        String email = request.getEmail() == null ? null : request.getEmail().trim();
        String phone = request.getPhoneNumber() == null ? null : request.getPhoneNumber().trim();
        String github = request.getGithubUrl() == null ? null : request.getGithubUrl().trim();
        String linkedin = request.getLinkedinUrl() == null ? null : request.getLinkedinUrl().trim();
        checkUniqueForUpdate(developerId, email, phone, emptyToNull(github), emptyToNull(linkedin));

        if (request.getName() != null) {
            developer.setName(request.getName().trim());
        }
        if (email != null) {
            developer.setEmail(email);
        }
        if (phone != null) {
            developer.setPhoneNumber(phone);
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio().trim());
        }
        if (request.getCity() != null) {
            developer.setCity(trimToNull(request.getCity()));
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (github != null) {
            developer.setGithubInURL(emptyToNull(github));
        }
        if (linkedin != null) {
            developer.setLinkedInURL(emptyToNull(linkedin));
        }
        if (request.getSkills() != null) {
            developer.setSkills(skillService.resolveSkills(request.getSkills()));
        }
        developer.setUpdatedAt(LocalDateTime.now());

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    /** Rejects values already used by ANOTHER developer. Null values are not checked. */
    private void checkUniqueForUpdate(Long developerId, String email, String phone,
                                      String github, String linkedin) {
        if (email != null && developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Email " + email + " is already registered");
        }
        if (phone != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
            throw new DuplicateResourceException("Phone number " + phone + " is already registered");
        }
        if (github != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(github, developerId)) {
            throw new DuplicateResourceException("GitHub URL " + github + " is already registered");
        }
        if (linkedin != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedin, developerId)) {
            throw new DuplicateResourceException("LinkedIn URL " + linkedin + " is already registered");
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String emptyToNull(String value) {
        return (value == null || value.isEmpty()) ? null : value;
    }
}
