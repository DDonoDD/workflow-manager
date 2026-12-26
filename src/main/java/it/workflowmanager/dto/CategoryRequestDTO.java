package it.workflowmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestDTO(

        @NotBlank(message = "Il nome della categoria è obbligatorio")
        @Size(max = 100, message = "Il nome della categoria non può superare 100 caratteri")
        String name,

        @Size(max = 1000, message = "La descrizione non può superare 1000 caratteri")
        String description

) {

    public CategoryRequestDTO {
        name = normalize(name);
        description = normalize(description);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}