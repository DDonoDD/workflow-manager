package it.workflowmanager.dto;

import java.math.BigDecimal;

public record OrderItemResponseDTO(
    Long id,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal,
    Long workOrderId,
    String orderNumber,
    Long productId,
    String productName,
    String productSku
) {}