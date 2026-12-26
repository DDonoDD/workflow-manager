package it.workflowmanager.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record WorkOrderRequestDTO(

        @NotBlank(message = "Il numero dell'ordine è obbligatorio")
        @Size(max = 255)
        String orderNumber,

        @NotNull(message = "La data dell'ordine è obbligatoria")
        LocalDate orderDate,

        @NotNull(message = "I giorni lavorativi sono obbligatori")
        @Min(value = 1, message = "I giorni lavorativi devono essere almeno 1")
        Integer workingDays,

        @NotBlank(message = "Lo stato dell'ordine è obbligatorio")
        String status,

        @NotNull(message = "L'ID del cliente è obbligatorio")
        Long customerId
) {}