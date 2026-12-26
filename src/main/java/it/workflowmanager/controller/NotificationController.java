package it.workflowmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import it.workflowmanager.dto.NotificationRequestDTO;
import it.workflowmanager.dto.NotificationResponseDTO;
import it.workflowmanager.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // ELENCO NOTIFICHE
    @GetMapping
    public List<NotificationResponseDTO> getAllNotifications() {
        return notificationService.getAllNotifications();
    }

    // NOTIFICHE NON LETTE
    @GetMapping("/unread")
    public List<NotificationResponseDTO> getUnreadNotifications() {
        return notificationService.getUnreadNotifications();
    }

    // SINGOLA NOTIFICA
    @GetMapping("/{id}")
    public NotificationResponseDTO getNotificationById(
            @PathVariable Long id) {

        return notificationService.getNotificationById(id);
    }

    // CREAZIONE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponseDTO createNotification(
            @Valid @RequestBody NotificationRequestDTO request) {

        return notificationService.createNotification(request);
    }

    // AGGIORNAMENTO
    @PutMapping("/{id}")
    public NotificationResponseDTO updateNotification(
            @PathVariable Long id,
            @Valid @RequestBody NotificationRequestDTO request) {

        return notificationService.updateNotification(id, request);
    }

    // SEGNARE COME LETTA
    @PatchMapping("/{id}/read")
    public NotificationResponseDTO markAsRead(@PathVariable Long id) {

        return notificationService.markAsRead(id);
    }

    // ELIMINAZIONE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(@PathVariable Long id) {

        notificationService.deleteNotification(id);
    }
}