package it.workflowmanager.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductRequestDTO(

        @NotBlank(message = "Il nome del prodotto è obbligatorio")
        @Size(max = 255, message = "Il nome non può superare 255 caratteri")
        String name,

        @Size(max = 1000, message = "La descrizione non può superare 1000 caratteri")
        String description,

        @NotBlank(message = "Lo SKU è obbligatorio")
        @Size(max = 100, message = "Lo SKU non può superare 100 caratteri")
        String sku,

        @NotNull(message = "Il prezzo è obbligatorio")
        @DecimalMin(value = "0.0", message = "Il prezzo non può essere negativo")
        BigDecimal price,

        @NotNull(message = "La quantità disponibile è obbligatoria")
        @Min(value = 0, message = "La quantità disponibile non può essere negativa")
        Integer stockQuantity,

        @NotNull(message = "Lo stato del prodotto è obbligatorio")
        Boolean active,

        @NotNull(message = "La categoria è obbligatoria")
        Long categoryId

) {}