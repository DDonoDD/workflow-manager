package it.workflowmanager.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.NotificationRequestDTO;
import it.workflowmanager.dto.NotificationResponseDTO;
import it.workflowmanager.entity.Notification;
import it.workflowmanager.entity.User;
import it.workflowmanager.entity.enums.Role;
import it.workflowmanager.exception.ResourceNotFoundException;
import it.workflowmanager.repository.NotificationRepository;
import it.workflowmanager.repository.UserRepository;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getAllNotifications() {

        User currentUser = getCurrentUser();

        List<Notification> notifications;

        if (isAdmin(currentUser)) {
            notifications = notificationRepository.findAllByOrderByCreatedAtDesc();
        } else {
            notifications = notificationRepository
                    .findByUser_IdOrderByCreatedAtDesc(currentUser.getId());
        }

        return notifications.stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationResponseDTO> getUnreadNotifications() {

        User currentUser = getCurrentUser();

        List<Notification> notifications;

        if (isAdmin(currentUser)) {
            notifications = notificationRepository
                    .findByReadFalseOrderByCreatedAtDesc();
        } else {
            notifications = notificationRepository
                    .findByUser_IdAndReadFalseOrderByCreatedAtDesc(
                            currentUser.getId());
        }

        return notifications.stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotificationResponseDTO getNotificationById(Long id) {

        User currentUser = getCurrentUser();

        Notification notification = findNotification(id);

        checkOwnership(notification, currentUser);

        return mapToResponseDTO(notification);
    }

    public NotificationResponseDTO createNotification(
            NotificationRequestDTO request) {

        User currentUser = getCurrentUser();

        User recipient = findUser(request.userId());

        if (!isAdmin(currentUser)
                && !recipient.getId().equals(currentUser.getId())) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Non puoi creare notifiche per altri utenti.");
        }

        Notification notification = new Notification();

        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setType(request.type());
        notification.setRead(false);
        notification.setUser(recipient);
        notification.setCreatedAt(LocalDateTime.now());

        Notification saved = notificationRepository.save(notification);

        return mapToResponseDTO(saved);
    }

    public NotificationResponseDTO updateNotification(
            Long id,
            NotificationRequestDTO request) {

        User currentUser = getCurrentUser();

        Notification notification = findNotification(id);

        checkOwnership(notification, currentUser);

        User recipient = findUser(request.userId());

        if (!isAdmin(currentUser)
                && !recipient.getId().equals(currentUser.getId())) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Non puoi assegnare notifiche ad altri utenti.");
        }

        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setType(request.type());
        notification.setUser(recipient);

        Notification updated = notificationRepository.save(notification);

        return mapToResponseDTO(updated);
    }

    public NotificationResponseDTO markAsRead(Long id) {

        User currentUser = getCurrentUser();

        Notification notification = findNotification(id);

        checkOwnership(notification, currentUser);

        notification.setRead(true);

        Notification updated = notificationRepository.save(notification);

        return mapToResponseDTO(updated);
    }

    public void deleteNotification(Long id) {

        User currentUser = getCurrentUser();

        Notification notification = findNotification(id);

        checkOwnership(notification, currentUser);

        notificationRepository.delete(notification);
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Utente non autenticato.");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utente autenticato non trovato."));
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    private void checkOwnership(
            Notification notification,
            User currentUser) {

        if (!isAdmin(currentUser)
                && !notification.getUser().getId().equals(currentUser.getId())) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Non hai i permessi per accedere a questa notifica.");
        }
    }

    private Notification findNotification(Long id) {

        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notifica non trovata con ID: " + id));
    }

    private User findUser(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utente non trovato con ID: " + userId));
    }

    private NotificationResponseDTO mapToResponseDTO(
            Notification notification) {

        User user = notification.getUser();

        return new NotificationResponseDTO(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.isRead(),
                notification.getCreatedAt(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
    }
}