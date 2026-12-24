package it.workflowmanager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.workflowmanager.entity.QuoteItem;

public interface QuoteItemRepository extends JpaRepository<QuoteItem, Long> {

    List<QuoteItem> findByQuote_Id(Long quoteId);

}
