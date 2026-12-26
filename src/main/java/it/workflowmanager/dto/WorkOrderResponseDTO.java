package it.workflowmanager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WorkOrderResponseDTO(

        Long id,
        String orderNumber,
        LocalDate orderDate,
        LocalDate deliveryDate,
        Integer workingDays,
        String status,
        BigDecimal totalAmount,

        Long customerId,
        String customerFirstName,
        String customerLastName,
        String customerCompanyName

) {}