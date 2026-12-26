package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import java.util.List;

/** PUT body. The owner cannot be changed, so there is no ownerId. */
public class UpdateProjectRequestDTO {

    @NotBlank
    @Size(max = 150)
    private String projectTitle;

    @NotBlank
    @Size(max = 255)
    private String description;

    @URL
    private String githubUrl;

    private List<@NotBlank @Size(max = 100) String> techStack;

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<@NotBlank @Size(max = 100) String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<@NotBlank @Size(max = 100) String> techStack) {
        this.techStack = techStack;
    }
}
