package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.workflowmanager.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

}