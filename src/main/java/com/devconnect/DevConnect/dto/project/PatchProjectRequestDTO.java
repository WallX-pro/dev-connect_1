package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * PATCH body. A setter runs only when the property is present in the JSON, so the
 * "present" set separates an omitted field (unchanged) from an explicit null.
 */
public class PatchProjectRequestDTO {

    private final Set<String> present = new HashSet<>();

    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    @Size(max = 150)
    private String projectTitle;

    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    @Size(max = 255)
    private String description;

    @URL
    private String githubUrl;

    // null or [] removes all skills
    private List<@NotBlank @Size(max = 100) String> techStack;

    public boolean has(String field) {
        return present.contains(field);
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        present.add("projectTitle");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        present.add("description");
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        present.add("githubUrl");
    }

    public List<@NotBlank @Size(max = 100) String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<@NotBlank @Size(max = 100) String> techStack) {
        this.techStack = techStack;
        present.add("techStack");
    }
}
