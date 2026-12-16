package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded summary DTO representing a project's owner without exposing full entity graphs.
 */
public class ProjectOwnerDTO {

    private Long id;
    private String name;
    private String email;

    public ProjectOwnerDTO() {}

    public static ProjectOwnerDTO from(Developer owner) {
        if (owner == null) {
            return null;
        }
        ProjectOwnerDTO dto = new ProjectOwnerDTO();
        dto.id = owner.getDeveloperId();
        dto.name = owner.getName();
        dto.email = owner.getEmail();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
