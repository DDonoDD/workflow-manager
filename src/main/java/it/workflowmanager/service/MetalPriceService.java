package it.workflowmanager.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

import org.springframework.stereotype.Service;

import it.workflowmanager.integration.metals.GoldApiClient;
import it.workflowmanager.integration.metals.MetalPriceResponse;

@Service
public class MetalPriceService {

    private static final double TROY_OUNCE_IN_GRAMS = 31.1034768;

    private static final Set<String> SUPPORTED_METALS =
            Set.of("XAU", "XPD");

    private final GoldApiClient goldApiClient;

    public MetalPriceService(GoldApiClient goldApiClient) {
        this.goldApiClient = goldApiClient;
    }

    public MetalPriceResponse getMetalPrice(String symbol) {

        if (symbol == null || !SUPPORTED_METALS.contains(symbol.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Metallo non supportato. Utilizzare XAU oppure XPD."
            );
        }

        MetalPriceResponse response =
                goldApiClient.getMetalPrice(symbol.toUpperCase());

        BigDecimal pricePerGram = BigDecimal.valueOf(response.price())
                .divide(
                        BigDecimal.valueOf(TROY_OUNCE_IN_GRAMS),
                        6,
                        RoundingMode.HALF_UP
                );

        return new MetalPriceResponse(
                response.currency(),
                response.currencySymbol(),
                response.exchangeRate(),
                response.name(),
                pricePerGram.doubleValue(),
                response.symbol(),
                response.updatedAt(),
                response.updatedAtReadable()
        );
    }
}