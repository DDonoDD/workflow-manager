
package it.workflowmanager.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import it.workflowmanager.entity.Quote;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    boolean existsByQuoteNumber(String quoteNumber);

    // RICERCA PER STATO

    List<Quote> findByStatusIgnoreCase(String status);

    // RICERCA PER CLIENTE

    List<Quote> findByCustomer_Id(Long customerId);

    // RICERCA PER STATO E CLIENTE

    List<Quote> findByStatusIgnoreCaseAndCustomer_Id(
            String status,
            Long customerId);

    // CONTEGGIO PREVENTIVI PER STATO

    long countByStatusIgnoreCase(String status);

    // VALORE TOTALE DEI PREVENTIVI PER STATO

    @Query("""
            SELECT COALESCE(SUM(q.totalAmount), 0)
            FROM Quote q
            WHERE UPPER(q.status) = UPPER(:status)
            """)
    BigDecimal sumTotalAmountByStatus(
            @Param("status") String status);
}
