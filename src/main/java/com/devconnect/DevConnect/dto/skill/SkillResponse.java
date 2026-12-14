package com.devconnect.DevConnect.dto.skill;

import com.devconnect.DevConnect.model.Skill;

/**
 * Bounded view of a Skill row. Used wherever a response needs more than the
 * skill name; list responses carry plain names instead.
 */
public record SkillResponse(
        Long id,
        String name,
        String category
) {
    public static SkillResponse from(Skill skill) {
        if (skill == null) {
            return null;
        }
        return new SkillResponse(skill.getId(), skill.getName(), skill.getCategory());
    }
}
