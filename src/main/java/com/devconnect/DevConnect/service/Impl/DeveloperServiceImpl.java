package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperSummaryDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryDTO> getDevelopersBySkill(String skill, String name, int count) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter must not be blank");
        }

        List<Developer> matched = (name != null && !name.isBlank())
                ? developerRepository.getDeveloperBySkillAndName(skill.trim(), name.trim())
                : developerRepository.getDeveloperBySkill(skill.trim());

        if (count > 0 && matched.size() > count) {
            matched = matched.subList(0, count);
        }

        return matched.stream()
                .map(DeveloperSummaryDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        if (developerRepository.existsByEmailOrPhoneNumber(dto.getEmail(), dto.getPhoneNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already exists with the same email or phone number"
            );
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(dto.getName());
        newDeveloper.setEmail(dto.getEmail());
        newDeveloper.setPhoneNumber(dto.getPhoneNumber());
        newDeveloper.setBio(dto.getBio());
        newDeveloper.setLinkedInURL(dto.getLinkedInUrl());
        newDeveloper.setGitHubURL(dto.getGithubUrl());
        newDeveloper.setYearsOfExperience(dto.getYearsOfExperience());

        if (dto.getSkillIds() != null) {
            List<Skill> resolvedSkills = skillService.resolveSkillsByIds(dto.getSkillIds());
            newDeveloper.setSkills(resolvedSkills);
        }

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);
        ensureUniqueContactForUpdate(developerId, dto.getEmail(), dto.getPhoneNumber());

        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setBio(dto.getBio());
        existing.setGitHubURL(dto.getGithubUrl());
        existing.setLinkedInURL(dto.getLinkedInUrl());
        existing.setYearsOfExperience(dto.getYearsOfExperience());

        List<Skill> resolvedSkills = dto.getSkillIds() != null
                ? skillService.resolveSkillsByIds(dto.getSkillIds())
                : new ArrayList<>();
        existing.setSkills(resolvedSkills);

        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (dto.getEmail() != null) {
            if (dto.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email must not be blank");
            }
            if (developerRepository.existsByEmailAndDeveloperIdNot(dto.getEmail(), developerId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use by another developer");
            }
            existing.setEmail(dto.getEmail());
        }

        if (dto.getPhoneNumber() != null) {
            if (dto.getPhoneNumber().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number must not be blank");
            }
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(dto.getPhoneNumber(), developerId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Phone number is already in use by another developer"
                );
            }
            existing.setPhoneNumber(dto.getPhoneNumber());
        }

        if (dto.getName() != null) {
            if (dto.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must not be blank");
            }
            existing.setName(dto.getName());
        }

        if (dto.getBio() != null) {
            if (dto.getBio().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bio must not be blank");
            }
            existing.setBio(dto.getBio());
        }

        if (dto.getGithubUrl() != null) {
            existing.setGitHubURL(dto.getGithubUrl());
        }

        if (dto.getLinkedInUrl() != null) {
            existing.setLinkedInURL(dto.getLinkedInUrl());
        }

        if (dto.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(dto.getYearsOfExperience());
        }

        if (dto.getSkillIds() != null) {
            List<Skill> resolvedSkills = skillService.resolveSkillsByIds(dto.getSkillIds());
            existing.setSkills(resolvedSkills);
        }

        Developer savedDeveloper = developerRepository.save(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId
                ));
    }

    private void ensureUniqueContactForUpdate(Long developerId, String email, String phoneNumber) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use by another developer");
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number is already in use by another developer"
            );
        }
    }
}
