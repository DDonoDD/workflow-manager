package it.workflowmanager.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.workflowmanager.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
            SELECT COALESCE(SUM(oi.subtotal), 0)
            FROM OrderItem oi
            WHERE oi.workOrder.id = :workOrderId
            """)
    BigDecimal calculateTotalByWorkOrderId(
            @Param("workOrderId") Long workOrderId);
}