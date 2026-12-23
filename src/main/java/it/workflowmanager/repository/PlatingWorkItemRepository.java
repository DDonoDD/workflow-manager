package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import it.workflowmanager.entity.PlatingWorkItem;

public interface PlatingWorkItemRepository
        extends JpaRepository<PlatingWorkItem, Long> {

}