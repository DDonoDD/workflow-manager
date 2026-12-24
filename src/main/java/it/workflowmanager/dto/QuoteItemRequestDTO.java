
package it.workflowmanager.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuoteItemRequestDTO(

    @NotNull(message = "La descrizione è obbligatoria.")
    @Size(min = 2, max = 255)
    String description,

    Long materialId,

    String metalSymbol,

    @NotNull(message = "La quantità è obbligatoria.")
    @DecimalMin(value = "0.000001", message = "La quantità deve essere positiva.")
    BigDecimal quantityInGrams,

    @NotNull(message = "Il costo della manodopera è obbligatorio.")
    @DecimalMin(value = "0.0", message = "La manodopera non può essere negativa.")
    BigDecimal laborCost,

    @NotNull(message = "Il costo energetico è obbligatorio.")
    @DecimalMin(value = "0.0", message = "Il costo energetico non può essere negativo.")
    BigDecimal energyCost,

    @NotNull(message = "I costi aggiuntivi sono obbligatori.")
    @DecimalMin(value = "0.0", message = "I costi aggiuntivi non possono essere negativi.")
    BigDecimal additionalCosts

) {}
