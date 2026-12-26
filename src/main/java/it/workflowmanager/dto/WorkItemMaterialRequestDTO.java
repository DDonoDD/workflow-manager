package it.workflowmanager.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record WorkItemMaterialRequestDTO(

    @NotNull(message = "La quantità utilizzata è obbligatoria")
    @DecimalMin(value = "0.000001", message = "La quantità deve essere positiva")
    BigDecimal quantityUsed,

    @NotNull(message = "L'ID della lavorazione è obbligatorio")
    Long workItemId,

    @NotNull(message = "L'ID del materiale è obbligatorio")
    Long materialId

) {}