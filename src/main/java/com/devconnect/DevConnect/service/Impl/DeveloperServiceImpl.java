package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private static final Set<String> SORTABLE =
            Set.of("developerId", "name", "email", "yearsOfExperience", "createdAt", "updatedAt");

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sortBy, String order) {
        if (!SORTABLE.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy must be one of " + SORTABLE);
        }
        Sort sort = order.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        return PageResponseDTO.from(developerRepository
                .findAll(PageRequest.of(page, size, sort))
                .map(DeveloperResponseDTO::from));
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(find(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill cannot be null or empty");
        }
        return developerRepository.findBySkillName(skill.trim()).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Developer", "email", request.getEmail());
        }
        if (developerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer", "phoneNumber", request.getPhoneNumber());
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillResolver.resolve(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = find(developerId);
        checkUnique(developerId, request.getEmail(), request.getPhoneNumber());

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillResolver.resolve(request.getSkills()));

        return saveUpdated(developer);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = find(developerId);

        requireValue(request.has("name"), request.getName(), "name");
        requireValue(request.has("email"), request.getEmail(), "email");
        requireValue(request.has("phoneNumber"), request.getPhoneNumber(), "phoneNumber");
        requireValue(request.has("bio"), request.getBio(), "bio");
        requireValue(request.has("yearsOfExperience"), request.getYearsOfExperience(), "yearsOfExperience");
        checkUnique(developerId, request.getEmail(), request.getPhoneNumber());

        if (request.has("name")) developer.setName(request.getName());
        if (request.has("email")) developer.setEmail(request.getEmail());
        if (request.has("phoneNumber")) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.has("bio")) developer.setBio(request.getBio());
        if (request.has("githubUrl")) developer.setGitHubURL(request.getGithubUrl());
        if (request.has("linkedInUrl")) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.has("yearsOfExperience")) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.has("skills")) developer.setSkills(skillResolver.resolve(request.getSkills()));

        return saveUpdated(developer);
    }

    private Developer find(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    // A null argument means "not being changed"
    private void checkUnique(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
        if (phoneNumber != null
                && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }
    }

    private void requireValue(boolean present, Object value, String field) {
        if (present && value == null) {
            throw new IllegalArgumentException(field + " cannot be null");
        }
    }

    private DeveloperResponseDTO saveUpdated(Developer developer) {
        // Set explicitly: changing only the skills does not fire @PreUpdate
        developer.setUpdatedAt(LocalDateTime.now());
        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }
}
