package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class SkillMapper {

    public SkillSummaryDTO toSummary(Skill skill) {
        SkillSummaryDTO dto = new SkillSummaryDTO();
        dto.setId(skill.getId());
        dto.setName(skill.getName());
        dto.setCategory(skill.getCategory());
        return dto;
    }

    /** Null-safe; sorted by name so responses are stable. */
    public List<SkillSummaryDTO> toSummaries(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream()
                .map(this::toSummary)
                .sorted(Comparator.comparing(SkillSummaryDTO::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
