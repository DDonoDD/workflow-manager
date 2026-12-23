
package it.workflowmanager.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import it.workflowmanager.entity.Notification;
import it.workflowmanager.entity.User;
import it.workflowmanager.repository.NotificationRepository;
import it.workflowmanager.repository.UserRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with id: " + id));
    }

    public Notification createNotification(Notification notification, Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        notification.setUser(user);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    public Notification updateNotification(Long id, Notification updatedNotification,
                                           Long userId) {

        Notification notification = getNotificationById(id);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        notification.setTitle(updatedNotification.getTitle());
        notification.setMessage(updatedNotification.getMessage());
        notification.setType(updatedNotification.getType());
        notification.setRead(updatedNotification.isRead());
        notification.setUser(user);

        return notificationRepository.save(notification);
    }

    public void deleteNotification(Long id) {
        Notification notification = getNotificationById(id);
        notificationRepository.delete(notification);
    }
}
