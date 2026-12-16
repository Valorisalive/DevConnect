package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import java.util.List;
import org.hibernate.validator.constraints.URL;

/**
 * PUT body (full update). Replaces title, description, githubUrl and tech stack.
 * Omitted githubUrl -> null, omitted techStackIds -> empty tech stack.
 * The owner is not changeable, so it is not part of this contract.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<Long> techStackIds;

    public UpdateProjectRequestDTO() {}

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; }

}
