package it.workflowmanager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WorkItemResponseDTO(

        Long id,
        String workItemType,

        String description,
        String treatmentType,
        String status,
        LocalDate startDate,
        LocalDate completionDate,
        BigDecimal cost,

        Long workOrderId,
        String orderNumber,

        // Campi specifici lavorazione galvanica
        String metalType,
        BigDecimal thickness,

        // Campi specifici controllo qualità
        String inspectionResult,
        String inspectorName,
        String notes

) {}