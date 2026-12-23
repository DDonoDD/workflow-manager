package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.workflowmanager.entity.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

}