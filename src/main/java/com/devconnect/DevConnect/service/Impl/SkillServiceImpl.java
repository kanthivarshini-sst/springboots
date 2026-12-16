package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillDTO> getAllSkills() {
        return skillRepository.findAll().stream()
                .map(SkillDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public SkillDTO createSkill(CreateSkillRequestDTO request) {
        String trimmedName = request.getName().trim();
        if (skillRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Skill already exists with name: " + trimmedName
            );
        }

        Skill skill = new Skill(trimmedName, request.getCategory().trim());
        Skill saved = skillRepository.save(skill);
        return SkillDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        if (uniqueIds.contains(null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill IDs must not contain null");
        }

        List<Skill> foundSkills = skillRepository.findAllById(uniqueIds);
        Map<Long, Skill> byId = foundSkills.stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));

        List<Long> missingIds = uniqueIds.stream()
                .filter(id -> !byId.containsKey(id))
                .toList();
        if (!missingIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Skill(s) not found with id(s): " + missingIds
            );
        }

        return uniqueIds.stream().map(byId::get).collect(Collectors.toCollection(ArrayList::new));
    }
}
