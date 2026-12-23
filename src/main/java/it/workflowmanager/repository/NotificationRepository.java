package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import it.workflowmanager.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

}