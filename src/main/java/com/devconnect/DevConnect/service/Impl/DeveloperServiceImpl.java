package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillLookup skillLookup;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                DeveloperMapper developerMapper,
                                SkillLookup skillLookup) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillLookup = skillLookup;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("developerId")).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return developerMapper.toResponse(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new InvalidRequestException("Query parameter 'skill' must not be blank");
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        String email = request.getEmail().trim();
        String phone = request.getPhoneNumber().trim();

        if (developerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
        if (developerRepository.existsByPhoneNumber(phone)) {
            throw new DuplicateResourceException("A developer with phone number '" + phone + "' already exists");
        }

        List<Skill> skills = skillLookup.resolve(request.getSkillIds());

        Developer developer = developerMapper.toEntity(request);
        developer.setSkills(skills);

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        // Resolve and check BEFORE changing the managed entity: Hibernate auto-flushes
        // dirty entities before queries, which would hit the DB unique constraints.
        List<Skill> skills = skillLookup.resolve(request.getSkillIds());
        assertEmailAvailable(request.getEmail().trim(), developerId);
        assertPhoneAvailable(request.getPhoneNumber().trim(), developerId);

        developerMapper.applyFullUpdate(developer, request);
        developer.setSkills(skills);

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        // Only validate what was sent. Blank values are rejected by the mapper (400).
        List<Skill> skills = request.getSkillIds() == null ? null : skillLookup.resolve(request.getSkillIds());
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            assertEmailAvailable(request.getEmail().trim(), developerId);
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()) {
            assertPhoneAvailable(request.getPhoneNumber().trim(), developerId);
        }

        developerMapper.applyPatch(developer, request);
        if (skills != null) {
            developer.setSkills(skills);
        }

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + developerId));
    }

    private void assertEmailAvailable(String email, Long selfId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, selfId)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
    }

    private void assertPhoneAvailable(String phone, Long selfId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, selfId)) {
            throw new DuplicateResourceException("A developer with phone number '" + phone + "' already exists");
        }
    }
}
