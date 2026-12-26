package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.*;
import java.util.List;

public interface DeveloperService {

    PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sortBy, String order);

    DeveloperResponseDTO getDeveloperById(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);

    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
