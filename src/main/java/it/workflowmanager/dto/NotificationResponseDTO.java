package it.workflowmanager.dto;

import java.time.LocalDateTime;

public record NotificationResponseDTO(
    Long id,
    String title,
    String message,
    String type,
    boolean read,
    LocalDateTime createdAt,
    Long userId,
    String userFirstName,
    String userLastName,
    String userEmail
) {}