package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillDTO;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    List<SkillDTO> getAllSkills();

    SkillDTO createSkill(CreateSkillRequestDTO request);

    List<Skill> resolveSkillsByIds(List<Long> skillIds);
}
