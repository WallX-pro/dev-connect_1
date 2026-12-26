package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class PatchDeveloperRequestDTO {

    private final Set<String> present = new HashSet<>();

    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    @Size(min = 2, max = 100)
    private String name;

    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    @Email
    @Size(max = 255)
    private String email;

    @Pattern(regexp = "^\\+[1-9]\\d{6,14}$", message = "Phone number must be in E.164 format")
    private String phoneNumber;

    @Pattern(regexp = "(?s).*\\S.*", message = "Must not be blank")
    @Size(max = 2000)
    private String bio;

    @URL
    private String githubUrl;

    @URL
    private String linkedInUrl;

    @Min(0)
    @Max(60)
    private Double yearsOfExperience;

    // null or [] removes all skills
    private List<@NotBlank @Size(max = 100) String> skills;

    public boolean has(String field) {
        return present.contains(field);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        present.add("name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        present.add("email");
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        present.add("phoneNumber");
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        present.add("bio");
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        present.add("githubUrl");
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        present.add("linkedInUrl");
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        present.add("yearsOfExperience");
    }

    public List<@NotBlank @Size(max = 100) String> getSkills() {
        return skills;
    }

    public void setSkills(List<@NotBlank @Size(max = 100) String> skills) {
        this.skills = skills;
        present.add("skills");
    }
}
