package it.workflowmanager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.workflowmanager.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUser_IdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUser_IdAndReadFalseOrderByCreatedAtDesc(Long userId);

    List<Notification> findAllByOrderByCreatedAtDesc();

    List<Notification> findByReadFalseOrderByCreatedAtDesc();

    long countByUser_IdAndReadFalse(Long userId);
}