package it.workflowmanager.dto;

import java.math.BigDecimal;

public record WorkItemMaterialResponseDTO(
    Long id,
    BigDecimal quantityUsed,
    Long workItemId,
    String workItemDescription,
    Long materialId,
    String materialName,
    String unitOfMeasure
) {}