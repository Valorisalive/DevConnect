package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import java.util.List;
import org.hibernate.validator.constraints.URL;

/**
 * PATCH body (partial update). Omitted or explicit null -> unchanged.
 * githubUrl: "" clears it. techStackIds: present (even []) replaces the tech stack.
 * projectTitle / description cannot be set to a blank string (400).
 */
public class PatchProjectRequestDTO {

    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String projectTitle;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<Long> techStackIds;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; }

}
