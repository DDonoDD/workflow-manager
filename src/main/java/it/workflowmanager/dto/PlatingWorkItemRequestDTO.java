package it.workflowmanager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlatingWorkItemRequestDTO(

        @NotBlank(message = "La descrizione è obbligatoria")
        @Size(max = 255)
        String description,

        @NotBlank(message = "Il tipo di trattamento è obbligatorio")
        String treatmentType,

        @NotBlank(message = "Lo stato è obbligatorio")
        String status,

        @NotNull(message = "La data di inizio è obbligatoria")
        LocalDate startDate,

        LocalDate completionDate,

        @NotNull(message = "Il costo è obbligatorio")
        @DecimalMin(value = "0.0", message = "Il costo non può essere negativo")
        BigDecimal cost,

        @NotNull(message = "L'ID dell'ordine è obbligatorio")
        Long workOrderId,

        @NotBlank(message = "Il tipo di metallo è obbligatorio")
        String metalType,

        @NotNull(message = "Lo spessore è obbligatorio")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Lo spessore deve essere maggiore di zero")
        BigDecimal thickness

) {}