package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the developer does not exist */
    DeveloperResponseDTO getDeveloperById(Long developerId);

    /** Case-insensitive skill search; an empty list means "no match". */
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /** @throws com.devconnect.DevConnect.exception.DuplicateResourceException if email or phone is already used */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);

    /** PUT: full update. */
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    /** PATCH: partial update, omitted fields stay unchanged. */
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
