package it.workflowmanager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record QuoteResponseDTO(

        Long id,

        String quoteNumber,

        LocalDateTime createdAt,

        LocalDate validUntil,

        String status,

        Long customerId,

        String customerName,

        BigDecimal materialCost,

        BigDecimal laborCost,

        BigDecimal additionalCosts,

        BigDecimal marginPercentage,

        BigDecimal totalAmount,

        List<QuoteItemResponseDTO> items

) {
}