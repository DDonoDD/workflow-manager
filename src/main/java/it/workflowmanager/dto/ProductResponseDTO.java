package it.workflowmanager.dto;

import java.math.BigDecimal;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        Integer stockQuantity,
        boolean active,
        Long categoryId,
        String categoryName,
        String categoryDescription
) {}