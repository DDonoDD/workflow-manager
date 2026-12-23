package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import it.workflowmanager.entity.WorkItem;

public interface WorkItemRepository extends JpaRepository<WorkItem, Long> {

}