package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import it.workflowmanager.entity.QualityControlWorkItem;

public interface QualityControlWorkItemRepository
        extends JpaRepository<QualityControlWorkItem, Long> {

}