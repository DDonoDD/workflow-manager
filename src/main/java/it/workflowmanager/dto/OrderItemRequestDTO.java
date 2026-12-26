package it.workflowmanager.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequestDTO(

    @NotNull(message = "La quantità è obbligatoria")
    @Min(value = 1, message = "La quantità deve essere almeno 1")
    Integer quantity,

    @NotNull(message = "L'ID dell'ordine è obbligatorio")
    Long workOrderId,

    @NotNull(message = "L'ID del prodotto è obbligatorio")
    Long productId

) {}