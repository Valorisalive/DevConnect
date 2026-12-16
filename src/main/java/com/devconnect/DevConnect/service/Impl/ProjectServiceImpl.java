package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillLookup skillLookup;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper,
                              SkillLookup skillLookup) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillLookup = skillLookup;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll(Sort.by("projectId")).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return projectMapper.toResponse(findProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new InvalidRequestException("Query parameter 'skill' must not be blank");
        }
        return projectRepository.findByTechStackSkill(skill.trim()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return projectRepository.findByOwner_DeveloperIdOrderByProjectIdAsc(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner (developer) not found with id " + request.getOwnerId()));

        String title = request.getProjectTitle().trim();
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getDeveloperId() + " already owns a project titled '" + title + "'");
        }

        List<Skill> techStack = skillLookup.resolve(request.getTechStackIds());

        Project project = projectMapper.toEntity(request, owner);
        project.setTechStack(techStack);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);

        // Resolve and check BEFORE mutating the managed entity (auto-flush on queries).
        List<Skill> techStack = skillLookup.resolve(request.getTechStackIds());
        assertTitleAvailable(project, request.getProjectTitle().trim());

        projectMapper.applyFullUpdate(project, request);
        project.setTechStack(techStack);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);

        List<Skill> techStack = request.getTechStackIds() == null ? null : skillLookup.resolve(request.getTechStackIds());
        if (request.getProjectTitle() != null && !request.getProjectTitle().isBlank()) {
            assertTitleAvailable(project, request.getProjectTitle().trim());
        }

        projectMapper.applyPatch(project, request);
        if (techStack != null) {
            project.setTechStack(techStack);
        }

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + id));
    }

    /** Duplicate rule: one owner cannot have two projects with the same title (case-insensitive). */
    private void assertTitleAvailable(Project project, String title) {
        Long ownerId = project.getOwner().getDeveloperId();
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                ownerId, title, project.getProjectId())) {
            throw new DuplicateResourceException(
                    "Developer " + ownerId + " already owns another project titled '" + title + "'");
        }
    }
}
