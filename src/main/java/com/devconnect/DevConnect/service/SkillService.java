package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    /**
     * Turns skill names from a request into Skill entities.
     * Names are trimmed, blanks are dropped, duplicates (ignoring case) are removed,
     * existing skills are reused (case-insensitive match) and unknown names are created.
     * A null or empty list gives an empty list.
     */
    List<Skill> resolveSkills(List<String> skillNames);
}
