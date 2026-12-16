package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import org.springframework.stereotype.Component;

import static com.devconnect.DevConnect.mapper.MapperSupport.*;

/**
 * Entity <-> DTO conversion for Developer. Related Skill entities are resolved by the
 * service (through the repository) and assigned there, not here.
 */
@Component
public class DeveloperMapper {

    private final SkillMapper skillMapper;

    public DeveloperMapper(SkillMapper skillMapper) {
        this.skillMapper = skillMapper;
    }

    /** New entity from a create request (skills are assigned by the service). */
    public Developer toEntity(CreateDeveloperRequestDTO dto) {
        Developer developer = new Developer();
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNumber(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio().trim());
        developer.setGitHubURL(trimOrNull(dto.getGithubUrl()));
        developer.setLinkedInURL(trimOrNull(dto.getLinkedInUrl()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        return developer;
    }

    /** PUT: every client-modifiable field is replaced. id/createdAt are untouched. */
    public void applyFullUpdate(Developer developer, UpdateDeveloperRequestDTO dto) {
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNumber(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio().trim());
        developer.setGitHubURL(trimOrNull(dto.getGithubUrl()));
        developer.setLinkedInURL(trimOrNull(dto.getLinkedInUrl()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
    }

    /** PATCH: only fields that were sent (non-null) are applied. Skills are handled by the service. */
    public void applyPatch(Developer developer, PatchDeveloperRequestDTO dto) {
        developer.setName(patchRequired(dto.getName(), developer.getName(), "name"));
        developer.setEmail(patchRequired(dto.getEmail(), developer.getEmail(), "email"));
        developer.setPhoneNumber(patchRequired(dto.getPhoneNumber(), developer.getPhoneNumber(), "phoneNumber"));
        developer.setBio(patchRequired(dto.getBio(), developer.getBio(), "bio"));
        developer.setGitHubURL(patchOptional(dto.getGithubUrl(), developer.getGitHubURL()));
        developer.setLinkedInURL(patchOptional(dto.getLinkedInUrl(), developer.getLinkedInURL()));
        if (dto.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(dto.getYearsOfExperience());
        }
    }

    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setGithubUrl(developer.getGitHubURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setSkills(skillMapper.toSummaries(developer.getSkills()));
        dto.setActiveProjectCount(developer.getActiveProjectCount());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    public DeveloperSummaryDTO toSummary(Developer developer) {
        DeveloperSummaryDTO dto = new DeveloperSummaryDTO();
        dto.setId(developer.getDeveloperId());
        dto.setName(developer.getName());
        return dto;
    }
}
