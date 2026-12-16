package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long id);

    /** Case-insensitive search on the project's tech stack; an empty list means "no match". */
    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /** Projects owned by the developer. @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the developer is unknown */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    /** PUT: full update. */
    ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request);

    /** PATCH: partial update, omitted fields stay unchanged. */
    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);
}
