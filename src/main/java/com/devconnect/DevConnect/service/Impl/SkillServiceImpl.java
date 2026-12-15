package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class SkillServiceImpl implements SkillService {

    /** Skill.category is NOT NULL; skills created from a request get this category. */
    static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }

        // lower-case key -> name as first written, keeping request order
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String raw : skillNames) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String name = raw.trim();
            uniqueNames.putIfAbsent(name.toLowerCase(Locale.ROOT), name);
        }

        List<Skill> skills = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY)));
            skills.add(skill);
        }
        return skills;
    }
}
