package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectSummaryDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter must not be blank");
        }
        return projectRepository.findBySkillName(skill.trim()).stream()
                .map(ProjectSummaryDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Developer not found with id: " + developerId
            );
        }
        return projectRepository.findAllByDeveloperId(developerId).stream()
                .map(ProjectSummaryDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        Developer owner = findDeveloperOrThrow(dto.getOwnerId(), "Owner developer not found with id: ");
        String title = dto.getProjectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project with title '" + title + "' already exists for owner id: " + owner.getDeveloperId()
            );
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(dto.getDescription().trim());
        project.setGithubUrl(dto.getGithubUrl());
        project.setOwner(owner);

        if (dto.getTechStackSkillIds() != null) {
            List<Skill> skills = skillService.resolveSkillsByIds(dto.getTechStackSkillIds());
            project.setTechStack(skills);
        }

        syncProjectMembers(project, owner, dto.getMembers());

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);
        Developer owner = findDeveloperOrThrow(dto.getOwnerId(), "Owner developer not found with id: ");
        String title = dto.getProjectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project with title '" + title + "' already exists for owner id: " + owner.getDeveloperId()
            );
        }

        existing.setProjectTitle(title);
        existing.setDescription(dto.getDescription().trim());
        existing.setGithubUrl(dto.getGithubUrl());
        existing.setOwner(owner);

        List<Skill> skills = dto.getTechStackSkillIds() != null
                ? skillService.resolveSkillsByIds(dto.getTechStackSkillIds())
                : new ArrayList<>();
        existing.setTechStack(skills);

        syncProjectMembers(existing, owner, dto.getMembers());

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);

        Developer targetOwner = dto.getOwnerId() != null
                ? findDeveloperOrThrow(dto.getOwnerId(), "Owner developer not found with id: ")
                : existing.getOwner();

        String targetTitle = existing.getProjectTitle();
        if (dto.getProjectTitle() != null) {
            if (dto.getProjectTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project title must not be blank");
            }
            targetTitle = dto.getProjectTitle().trim();
        }

        if ((dto.getProjectTitle() != null || dto.getOwnerId() != null)
                && projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                        targetTitle, targetOwner.getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project with title '" + targetTitle + "' already exists for owner id: " + targetOwner.getDeveloperId()
            );
        }

        existing.setProjectTitle(targetTitle);
        existing.setOwner(targetOwner);

        if (dto.getDescription() != null) {
            if (dto.getDescription().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description must not be blank");
            }
            existing.setDescription(dto.getDescription().trim());
        }

        if (dto.getGithubUrl() != null) {
            existing.setGithubUrl(dto.getGithubUrl());
        }

        if (dto.getTechStackSkillIds() != null) {
            List<Skill> skills = skillService.resolveSkillsByIds(dto.getTechStackSkillIds());
            existing.setTechStack(skills);
        }

        if (dto.getMembers() != null) {
            syncProjectMembers(existing, targetOwner, dto.getMembers());
        } else if (dto.getOwnerId() != null) {
            ensureOwnerMembership(existing, targetOwner);
        }

        Project saved = projectRepository.save(existing);
        return ProjectResponseDTO.from(saved);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + id
                ));
    }

    private Developer findDeveloperOrThrow(Long developerId, String messagePrefix) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        messagePrefix + developerId
                ));
    }

    private void syncProjectMembers(Project project,
                                    Developer owner,
                                    List<ProjectMemberRequestDTO> memberDtos) {
        Map<Long, ProjectMemberRole> desiredRoles = new LinkedHashMap<>();
        desiredRoles.put(owner.getDeveloperId(), ProjectMemberRole.OWNER);

        if (memberDtos != null) {
            for (ProjectMemberRequestDTO memberDto : memberDtos) {
                Long memberId = memberDto.getDeveloperId();
                if (memberId.equals(owner.getDeveloperId())) {
                    continue;
                }
                if (desiredRoles.containsKey(memberId)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Duplicate member developerId in request: " + memberId
                    );
                }
                ProjectMemberRole role = memberDto.getRole() != null
                        ? memberDto.getRole()
                        : ProjectMemberRole.CONTRIBUTOR;
                desiredRoles.put(memberId, role);
            }
        }

        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }

        Map<Long, ProjectMember> existingByDevId = new LinkedHashMap<>();
        Iterator<ProjectMember> iterator = project.getMembers().iterator();
        while (iterator.hasNext()) {
            ProjectMember existingMember = iterator.next();
            Long devId = existingMember.getDeveloper().getDeveloperId();
            if (!desiredRoles.containsKey(devId)) {
                iterator.remove();
            } else {
                existingByDevId.put(devId, existingMember);
            }
        }

        for (Map.Entry<Long, ProjectMemberRole> entry : desiredRoles.entrySet()) {
            Long devId = entry.getKey();
            ProjectMemberRole role = entry.getValue();
            ProjectMember existingMember = existingByDevId.get(devId);
            if (existingMember != null) {
                existingMember.setRole(role);
            } else {
                Developer memberDeveloper = devId.equals(owner.getDeveloperId())
                        ? owner
                        : findDeveloperOrThrow(devId, "Member developer not found with id: ");
                project.getMembers().add(new ProjectMember(memberDeveloper, project, role));
            }
        }
    }

    private void ensureOwnerMembership(Project project, Developer newOwner) {
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        boolean found = false;
        for (ProjectMember member : project.getMembers()) {
            if (member.getDeveloper().getDeveloperId().equals(newOwner.getDeveloperId())) {
                member.setRole(ProjectMemberRole.OWNER);
                found = true;
                break;
            }
        }
        if (!found) {
            project.getMembers().add(new ProjectMember(newOwner, project, ProjectMemberRole.OWNER));
        }
    }
}
