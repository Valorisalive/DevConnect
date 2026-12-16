package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import org.springframework.stereotype.Component;

import static com.devconnect.DevConnect.mapper.MapperSupport.*;

/**
 * Entity <-> DTO conversion for Project. Owner and Skill entities are resolved by the
 * service through repositories and assigned there.
 */
@Component
public class ProjectMapper {

    private final SkillMapper skillMapper;
    private final DeveloperMapper developerMapper;

    public ProjectMapper(SkillMapper skillMapper, DeveloperMapper developerMapper) {
        this.skillMapper = skillMapper;
        this.developerMapper = developerMapper;
    }

    /** New entity from a create request; the resolved owner is passed in by the service. */
    public Project toEntity(CreateProjectRequestDTO dto, Developer owner) {
        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle().trim());
        project.setDescription(dto.getDescription().trim());
        project.setGithubUrl(trimOrNull(dto.getGithubUrl()));
        project.setOwner(owner);
        return project;
    }

    /** PUT: replaces title, description and githubUrl. id, owner, members, createdAt are preserved. */
    public void applyFullUpdate(Project project, UpdateProjectRequestDTO dto) {
        project.setProjectTitle(dto.getProjectTitle().trim());
        project.setDescription(dto.getDescription().trim());
        project.setGithubUrl(trimOrNull(dto.getGithubUrl()));
    }

    /** PATCH: only fields that were sent (non-null) are applied. Tech stack is handled by the service. */
    public void applyPatch(Project project, PatchProjectRequestDTO dto) {
        project.setProjectTitle(patchRequired(dto.getProjectTitle(), project.getProjectTitle(), "projectTitle"));
        project.setDescription(patchRequired(dto.getDescription(), project.getDescription(), "description"));
        project.setGithubUrl(patchOptional(dto.getGithubUrl(), project.getGithubUrl()));
    }

    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setId(project.getProjectId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setDescription(project.getDescription());
        dto.setGithubUrl(project.getGithubUrl());
        dto.setOwner(project.getOwner() == null ? null : developerMapper.toSummary(project.getOwner()));
        dto.setTechStack(skillMapper.toSummaries(project.getTechStack()));
        dto.setCreatedAt(project.getCreatedAt());
        return dto;
    }
}
