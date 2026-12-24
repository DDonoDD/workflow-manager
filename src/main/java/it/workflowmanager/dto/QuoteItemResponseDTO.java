
package it.workflowmanager.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record QuoteItemResponseDTO(

    Long id,
    String description,
    Long materialId,
    String materialName,
    String metalSymbol,
    BigDecimal quantityInGrams,
    BigDecimal appliedPricePerGram,
    BigDecimal materialSurchargePercentage,
    Instant priceTimestamp,
    BigDecimal materialCost,
    BigDecimal laborCost,
    BigDecimal energyCost,
    BigDecimal additionalCosts,
    BigDecimal totalCost

) {}
