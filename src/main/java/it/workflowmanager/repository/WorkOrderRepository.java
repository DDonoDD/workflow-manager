package it.workflowmanager.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.workflowmanager.entity.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    // Ricerca per numero ordine
    List<WorkOrder> findByOrderNumberContainingIgnoreCase(String orderNumber);

    // Ricerca per stato
    List<WorkOrder> findByStatusIgnoreCase(String status);

    // Ricerca per cliente
    List<WorkOrder> findByCustomer_Id(Long customerId);

    // Ricerca per data ordine
    List<WorkOrder> findByOrderDateBetween(LocalDate startDate, LocalDate endDate);

    // Ricerca per data di consegna
    List<WorkOrder> findByDeliveryDateBetween(LocalDate startDate, LocalDate endDate);

    // Ricerca combinata per stato e cliente
    List<WorkOrder> findByStatusIgnoreCaseAndCustomer_Id(String status, Long customerId);

    // Ricerca ordini con importo superiore a un valore
    List<WorkOrder> findByTotalAmountGreaterThanEqual(BigDecimal amount);

    // Conteggio ordini per stato
    long countByStatusIgnoreCase(String status);

    // Calcolo del valore economico complessivo degli ordini
    @Query("SELECT COALESCE(SUM(w.totalAmount), 0) FROM WorkOrder w")
    BigDecimal calculateTotalOrderAmount();

    // Calcolo del valore complessivo degli ordini per stato
    @Query("SELECT COALESCE(SUM(w.totalAmount), 0) FROM WorkOrder w WHERE LOWER(w.status) = LOWER(:status)")
    BigDecimal calculateTotalAmountByStatus(@Param("status") String status);
}