package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectSummaryDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long id);

    List<ProjectSummaryDTO> getProjectsBySkill(String skill);

    List<ProjectSummaryDTO> getProjectsByDeveloperId(Long id);

    ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO);

    ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO);

    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO);
}
