package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import java.time.LocalDateTime;
import java.util.List;

/** Project as returned to clients: owner and skills are bounded summaries, never entity graphs. */
public class ProjectResponseDTO {

    private Long id;

    private String projectTitle;

    private String description;

    private String githubUrl;

    private DeveloperSummaryDTO owner;

    private List<SkillSummaryDTO> techStack;

    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public DeveloperSummaryDTO getOwner() { return owner; }
    public void setOwner(DeveloperSummaryDTO owner) { this.owner = owner; }

    public List<SkillSummaryDTO> getTechStack() { return techStack; }
    public void setTechStack(List<SkillSummaryDTO> techStack) { this.techStack = techStack; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

}
