package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Resolves skill IDs from a request into Skill entities through the repository. */
@Component
public class SkillLookup {

    private final SkillRepository skillRepository;

    public SkillLookup(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * @return the skills for the given IDs (duplicates ignored); empty list for null/empty input
     * @throws ResourceNotFoundException if any ID does not exist
     */
    public List<Skill> resolve(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (skillIds.contains(null)) {
            throw new InvalidRequestException("Skill IDs must not contain null");
        }
        Set<Long> distinctIds = new LinkedHashSet<>(skillIds);
        List<Skill> found = skillRepository.findAllById(distinctIds);

        if (found.size() != distinctIds.size()) {
            Set<Long> missing = new LinkedHashSet<>(distinctIds);
            found.forEach(skill -> missing.remove(skill.getId()));
            throw new ResourceNotFoundException("Skill not found with id(s): " + missing);
        }
        return new ArrayList<>(found);
    }
}
