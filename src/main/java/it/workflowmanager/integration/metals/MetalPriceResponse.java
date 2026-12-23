package it.workflowmanager.integration.metals;

import java.time.Instant;

public record MetalPriceResponse(
        String currency,
        String currencySymbol,
        double exchangeRate,
        String name,
        double price,
        String symbol,
        Instant updatedAt,
        String updatedAtReadable
) {
}