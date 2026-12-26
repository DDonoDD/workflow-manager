package it.workflowmanager.dto;

import it.workflowmanager.entity.enums.Role;
import jakarta.validation.constraints.NotNull;

public class RoleUpdateRequestDTO {

    @NotNull(message = "Il ruolo è obbligatorio.")
    private Role role;

    public RoleUpdateRequestDTO() {
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}