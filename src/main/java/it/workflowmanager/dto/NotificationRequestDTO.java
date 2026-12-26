package it.workflowmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequestDTO(

        @NotBlank(message = "Il titolo è obbligatorio")
        @Size(max = 255, message = "Il titolo non può superare 255 caratteri")
        String title,

        @NotBlank(message = "Il messaggio è obbligatorio")
        @Size(max = 2000, message = "Il messaggio non può superare 2000 caratteri")
        String message,

        @NotBlank(message = "Il tipo di notifica è obbligatorio")
        @Size(max = 50, message = "Il tipo non può superare 50 caratteri")
        String type,

        @NotNull(message = "L'ID dell'utente è obbligatorio")
        Long userId

) {
    public NotificationRequestDTO {
        title = normalize(title);
        message = normalize(message);
        type = normalize(type);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}