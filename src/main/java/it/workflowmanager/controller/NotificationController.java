
package it.workflowmanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import it.workflowmanager.entity.Notification;
import it.workflowmanager.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Notification> getAllNotifications() {
        return notificationService.getAllNotifications();
    }

    @GetMapping("/{id}")
    public Notification getNotificationById(@PathVariable Long id) {
        return notificationService.getNotificationById(id);
    }

    @PostMapping
    public Notification createNotification(
            @RequestBody Notification notification,
            @RequestParam Long userId) {
        return notificationService.createNotification(notification, userId);
    }

    @PutMapping("/{id}")
    public Notification updateNotification(
            @PathVariable Long id,
            @RequestBody Notification notification,
            @RequestParam Long userId) {
        return notificationService.updateNotification(id, notification, userId);
    }

    @DeleteMapping("/{id}")
    public String deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return "Notification deleted successfully";
    }
}
