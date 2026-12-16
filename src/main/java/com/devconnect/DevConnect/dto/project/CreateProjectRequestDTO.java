package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import java.util.List;
import org.hibernate.validator.constraints.URL;

/** POST body. The owner is chosen once, at creation. id / createdAt are server-controlled. */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Project title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @NotNull(message = "ownerId is required")
    private Long ownerId;

    private List<Long> techStackIds;

    public CreateProjectRequestDTO() {}

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; }

}
