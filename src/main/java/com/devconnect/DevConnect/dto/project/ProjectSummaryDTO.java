package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Bounded summary DTO used for project list and search responses.
 */
public class ProjectSummaryDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private String ownerName;
    private List<String> techStack;
    private int memberCount;
    private LocalDateTime createdAt;

    public ProjectSummaryDTO() {}

    public static ProjectSummaryDTO from(Project project) {
        ProjectSummaryDTO summary = new ProjectSummaryDTO();
        summary.id = project.getProjectId();
        summary.projectTitle = project.getProjectTitle();
        summary.description = project.getDescription();
        summary.githubUrl = project.getGithubUrl();
        if (project.getOwner() != null) {
            summary.ownerId = project.getOwner().getDeveloperId();
            summary.ownerName = project.getOwner().getName();
        }
        summary.techStack = project.getTechStack() != null
                ? project.getTechStack().stream()
                    .map(Skill::getName)
                    .sorted()
                    .collect(Collectors.toList())
                : List.of();
        summary.memberCount = project.getMembers() != null ? project.getMembers().size() : 0;
        summary.createdAt = project.getCreatedAt();
        return summary;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
