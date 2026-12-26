package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponses(projectRepository.findAll(Sort.by("projectId")));
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(find(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }
        return toResponses(projectRepository.findBySkillName(skill.trim()));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return toResponses(projectRepository.findByDeveloper(developerId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", request.getOwnerId()));

        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(
                owner.getDeveloperId(), request.getProjectTitle())) {
            throw new DuplicateResourceException("Project", "projectTitle", request.getProjectTitle());
        }

        Project project = new Project();
        project.setOwner(owner);
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = find(id);
        checkTitle(project, request.getProjectTitle());

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO patchProject(Long id, PatchProjectRequestDTO request) {
        Project project = find(id);

        if (request.has("projectTitle")) {
            if (request.getProjectTitle() == null) {
                throw new IllegalArgumentException("projectTitle cannot be null");
            }
            checkTitle(project, request.getProjectTitle());
        }
        if (request.has("description") && request.getDescription() == null) {
            throw new IllegalArgumentException("description cannot be null");
        }

        if (request.has("projectTitle")) project.setProjectTitle(request.getProjectTitle());
        if (request.has("description")) project.setDescription(request.getDescription());
        if (request.has("githubUrl")) project.setGithubUrl(request.getGithubUrl());
        if (request.has("techStack")) project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(project);
    }

    private Project find(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private void checkTitle(Project project, String title) {
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                project.getOwner().getDeveloperId(), title, project.getProjectId())) {
            throw new DuplicateResourceException("Project", "projectTitle", title);
        }
    }

    private List<ProjectResponseDTO> toResponses(List<Project> projects) {
        return projects.stream().map(ProjectResponseDTO::from).toList();
    }
}
