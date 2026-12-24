
package it.workflowmanager.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import it.workflowmanager.dto.QuoteItemRequestDTO;
import it.workflowmanager.dto.QuoteItemResponseDTO;
import it.workflowmanager.dto.QuoteResponseDTO;
import it.workflowmanager.entity.Quote;
import it.workflowmanager.service.QuoteService;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    // ELENCO PREVENTIVI

    @GetMapping
    public List<QuoteResponseDTO> getAllQuotes() {
        return quoteService.getAllQuoteResponses();
    }

    // SINGOLO PREVENTIVO

    @GetMapping("/{id}")
    public QuoteResponseDTO getQuoteById(@PathVariable Long id) {
        return quoteService.getQuoteResponseById(id);
    }

    // RICERCA PER STATO

    @GetMapping("/by-status")
    public List<QuoteResponseDTO> getQuotesByStatus(
            @RequestParam String status) {

        return quoteService.getQuotesByStatus(status);
    }

    // RICERCA PER CLIENTE

    @GetMapping("/by-customer/{customerId}")
    public List<QuoteResponseDTO> getQuotesByCustomer(
            @PathVariable Long customerId) {

        return quoteService.getQuotesByCustomer(customerId);
    }

    // RICERCA PER STATO E CLIENTE

    @GetMapping("/search-by-status-and-customer")
    public List<QuoteResponseDTO> getQuotesByStatusAndCustomer(
            @RequestParam String status,
            @RequestParam Long customerId) {

        return quoteService.getQuotesByStatusAndCustomer(
                status,
                customerId);
    }

    // CONTEGGIO PER STATO

    @GetMapping("/statistics/count-by-status")
    public long countQuotesByStatus(
            @RequestParam String status) {

        return quoteService.countQuotesByStatus(status);
    }

    // SOMMA IMPORTI PER STATO

    @GetMapping("/statistics/total-amount-by-status")
    public BigDecimal getTotalAmountByStatus(
            @RequestParam String status) {

        return quoteService.getTotalAmountByStatus(status);
    }

    // CREAZIONE BOZZA

    @PostMapping("/draft")
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteResponseDTO createDraft(
            @RequestParam Long customerId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate validUntil) {

        Quote quote = quoteService.createDraft(customerId, validUntil);

        return quoteService.getQuoteResponseById(quote.getId());
    }

    // AGGIUNTA RIGA

    @PostMapping("/{quoteId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteItemResponseDTO addItem(
            @PathVariable Long quoteId,
            @Valid @RequestBody QuoteItemRequestDTO request) {

        return quoteService.addItem(quoteId, request);
    }

    // ELIMINAZIONE RIGA

    @DeleteMapping("/{quoteId}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(
            @PathVariable Long quoteId,
            @PathVariable Long itemId) {

        quoteService.removeItem(quoteId, itemId);
    }

    // RICALCOLO TOTALI

    @PutMapping("/{quoteId}/recalculate")
    public QuoteResponseDTO recalculateTotals(
            @PathVariable Long quoteId,
            @RequestParam(required = false) BigDecimal marginPercentage) {

        if (marginPercentage == null) {
            quoteService.recalculateTotals(quoteId);
        } else {
            quoteService.recalculateTotals(
                    quoteId,
                    marginPercentage);
        }

        return quoteService.getQuoteResponseById(quoteId);
    }

    // EMISSIONE PREVENTIVO

    @PostMapping("/{quoteId}/issue")
    public QuoteResponseDTO issueQuote(@PathVariable Long quoteId) {

        quoteService.issueQuote(quoteId);

        return quoteService.getQuoteResponseById(quoteId);
    }

    // ACCETTAZIONE PREVENTIVO

    @PostMapping("/{quoteId}/accept")
    public QuoteResponseDTO acceptQuote(@PathVariable Long quoteId) {

        quoteService.acceptQuote(quoteId);

        return quoteService.getQuoteResponseById(quoteId);
    }

    // RIFIUTO PREVENTIVO

    @PostMapping("/{quoteId}/reject")
    public QuoteResponseDTO rejectQuote(@PathVariable Long quoteId) {

        quoteService.rejectQuote(quoteId);

        return quoteService.getQuoteResponseById(quoteId);
    }
}
