package it.workflowmanager.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.QuoteItemRequestDTO;
import it.workflowmanager.dto.QuoteItemResponseDTO;
import it.workflowmanager.dto.QuoteResponseDTO;
import it.workflowmanager.entity.Customer;
import it.workflowmanager.entity.Material;
import it.workflowmanager.entity.Quote;
import it.workflowmanager.entity.QuoteItem;
import it.workflowmanager.exception.ResourceNotFoundException;
import it.workflowmanager.integration.metals.MetalPriceResponse;
import it.workflowmanager.repository.CustomerRepository;
import it.workflowmanager.repository.MaterialRepository;
import it.workflowmanager.repository.QuoteItemRepository;
import it.workflowmanager.repository.QuoteRepository;

@Service
@Transactional
public class QuoteService {

    private static final BigDecimal MATERIAL_SURCHARGE =
            new BigDecimal("13.00");

    private static final BigDecimal DEFAULT_MARGIN =
            new BigDecimal("25.00");

    private static final BigDecimal ONE_HUNDRED =
            new BigDecimal("100");

    private static final BigDecimal ZERO =
            BigDecimal.ZERO;

    private final QuoteRepository quoteRepository;
    private final QuoteItemRepository quoteItemRepository;
    private final CustomerRepository customerRepository;
    private final MaterialRepository materialRepository;
    private final MetalPriceService metalPriceService;

    public QuoteService(
            QuoteRepository quoteRepository,
            QuoteItemRepository quoteItemRepository,
            CustomerRepository customerRepository,
            MaterialRepository materialRepository,
            MetalPriceService metalPriceService) {

        this.quoteRepository = quoteRepository;
        this.quoteItemRepository = quoteItemRepository;
        this.customerRepository = customerRepository;
        this.materialRepository = materialRepository;
        this.metalPriceService = metalPriceService;
    }

    // RECUPERO PREVENTIVI

    @Transactional(readOnly = true)
    public List<Quote> getAllQuotes() {
        return quoteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Quote getQuoteById(Long id) {
        return quoteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Preventivo non trovato con ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<QuoteResponseDTO> getAllQuoteResponses() {
        return getAllQuotes().stream()
                .map(this::toQuoteResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuoteResponseDTO getQuoteResponseById(Long id) {
        return toQuoteResponse(getQuoteById(id));
    }

    // RICERCA PER STATO

    @Transactional(readOnly = true)
    public List<QuoteResponseDTO> getQuotesByStatus(String status) {

        validateStatus(status);

        return quoteRepository.findByStatusIgnoreCase(status.trim())
                .stream()
                .map(this::toQuoteResponse)
                .toList();
    }

    // RICERCA PER CLIENTE

    @Transactional(readOnly = true)
    public List<QuoteResponseDTO> getQuotesByCustomer(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException(
                    "Cliente non trovato con ID: " + customerId);
        }

        return quoteRepository.findByCustomer_Id(customerId)
                .stream()
                .map(this::toQuoteResponse)
                .toList();
    }

    // RICERCA PER STATO E CLIENTE

    @Transactional(readOnly = true)
    public List<QuoteResponseDTO> getQuotesByStatusAndCustomer(
            String status,
            Long customerId) {

        validateStatus(status);

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException(
                    "Cliente non trovato con ID: " + customerId);
        }

        return quoteRepository
                .findByStatusIgnoreCaseAndCustomer_Id(
                        status.trim(),
                        customerId)
                .stream()
                .map(this::toQuoteResponse)
                .toList();
    }

    // CONTEGGIO PER STATO

    @Transactional(readOnly = true)
    public long countQuotesByStatus(String status) {

        validateStatus(status);

        return quoteRepository.countByStatusIgnoreCase(status.trim());
    }

    // SOMMA IMPORTI PER STATO

    @Transactional(readOnly = true)
    public BigDecimal getTotalAmountByStatus(String status) {

        validateStatus(status);

        return quoteRepository.sumTotalAmountByStatus(status.trim());
    }

    // CREAZIONE BOZZA


    public Quote createDraft(Long customerId, LocalDate validUntil) {

    // VALIDAZIONE DATA DI SCADENZA
    if (validUntil == null || validUntil.isBefore(LocalDate.now())) {
        throw new IllegalArgumentException(
                "La data di scadenza non può essere nel passato.");
    }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente non trovato con ID: " + customerId));

        Quote quote = new Quote();

        quote.setCustomer(customer);
        quote.setValidUntil(validUntil);
        quote.setStatus("BOZZA");
        quote.setMarginPercentage(DEFAULT_MARGIN);

        quote = quoteRepository.save(quote);

        String quoteNumber = String.format(
                "PRE-%d-%05d",
                LocalDate.now().getYear(),
                quote.getId());

        quote.setQuoteNumber(quoteNumber);

        return quoteRepository.save(quote);
    }

    // AGGIUNTA RIGA AL PREVENTIVO

    public QuoteItemResponseDTO addItem(
            Long quoteId,
            QuoteItemRequestDTO request) {

        Quote quote = getQuoteById(quoteId);

        checkDraft(quote);

        validateItemRequest(request);

        QuoteItem item = new QuoteItem();

        item.setQuote(quote);
        item.setDescription(request.description());
        item.setQuantityInGrams(request.quantityInGrams());

        item.setLaborCost(request.laborCost());
        item.setEnergyCost(request.energyCost());
        item.setAdditionalCosts(request.additionalCosts());

        BigDecimal pricePerGram;
        BigDecimal surcharge;
        Instant priceTimestamp;

        // ORO E PALLADIO

        if (request.metalSymbol() != null
                && !request.metalSymbol().isBlank()) {

            if (request.materialId() != null) {
                throw new IllegalArgumentException(
                        "Specificare il metallo prezioso oppure il materiale di catalogo, non entrambi.");
            }

            String symbol = request.metalSymbol()
                    .trim()
                    .toUpperCase();

            MetalPriceResponse marketPrice =
                    metalPriceService.getMetalPrice(symbol);

            pricePerGram = BigDecimal.valueOf(marketPrice.price());

            priceTimestamp = marketPrice.updatedAt();

            surcharge = MATERIAL_SURCHARGE;

            item.setMetalSymbol(symbol);
            item.setMaterial(null);
        }

        // MATERIALI DA CATALOGO

        else if (request.materialId() != null) {

            Material material = materialRepository.findById(
                    request.materialId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Materiale non trovato con ID: "
                                    + request.materialId()));

            if (!"g".equalsIgnoreCase(material.getUnitOfMeasure())) {
                throw new IllegalArgumentException(
                        "Il materiale deve avere unità di misura in grammi.");
            }

            if (material.getUnitCost() == null
                    || material.getUnitCost().signum() < 0) {
                throw new IllegalArgumentException(
                        "Il prezzo del materiale non è valido.");
            }

            pricePerGram = material.getUnitCost();

            priceTimestamp = Instant.now();

            surcharge = ZERO;

            item.setMaterial(material);
            item.setMetalSymbol(null);
        }

        else {
            throw new IllegalArgumentException(
                    "Specificare un metallo prezioso oppure un materiale di catalogo.");
        }

        // CALCOLO COSTO MATERIALE

        BigDecimal surchargeMultiplier = BigDecimal.ONE.add(
                surcharge.divide(
                        ONE_HUNDRED,
                        6,
                        RoundingMode.HALF_UP));

        BigDecimal materialCost = request.quantityInGrams()
                .multiply(pricePerGram)
                .multiply(surchargeMultiplier)
                .setScale(2, RoundingMode.HALF_UP);

        item.setAppliedPricePerGram(pricePerGram);
        item.setPriceTimestamp(priceTimestamp);
        item.setMaterialSurchargePercentage(surcharge);
        item.setMaterialCost(materialCost);

        // CALCOLO COSTO COMPLESSIVO DELLA RIGA

        BigDecimal totalCost = materialCost
                .add(request.laborCost())
                .add(request.energyCost())
                .add(request.additionalCosts())
                .setScale(2, RoundingMode.HALF_UP);

        item.setTotalCost(totalCost);

        QuoteItem savedItem = quoteItemRepository.save(item);

        recalculateTotals(quoteId);

        return toItemResponse(savedItem);
    }

    // RIMOZIONE RIGA

    public void removeItem(Long quoteId, Long itemId) {

        Quote quote = getQuoteById(quoteId);

        checkDraft(quote);

        QuoteItem item = quoteItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Riga preventivo non trovata con ID: " + itemId));

        if (item.getQuote() == null
                || !item.getQuote().getId().equals(quoteId)) {
            throw new IllegalArgumentException(
                    "La riga indicata non appartiene a questo preventivo.");
        }

        quoteItemRepository.delete(item);

        recalculateTotals(quoteId);
    }

    // GESTIONE STATO PREVENTIVO

    public Quote issueQuote(Long quoteId) {

        Quote quote = getQuoteById(quoteId);

        checkDraft(quote);

        if (quote.getValidUntil() == null
        || quote.getValidUntil().isBefore(LocalDate.now())) {
           throw new IllegalStateException(
            "Non è possibile emettere un preventivo scaduto.");
}

        List<QuoteItem> items =
                quoteItemRepository.findByQuote_Id(quoteId);

        if (items.isEmpty()) {
            throw new IllegalStateException(
                    "Non è possibile emettere un preventivo senza righe.");
        }

        recalculateTotals(quoteId);

        quote.setStatus("EMESSO");

        return quoteRepository.save(quote);
    }

    public Quote acceptQuote(Long quoteId) {

        Quote quote = getQuoteById(quoteId);

        if (!"EMESSO".equalsIgnoreCase(quote.getStatus())) {
            throw new IllegalStateException(
                    "È possibile accettare solamente un preventivo emesso.");
        }

        quote.setStatus("ACCETTATO");

        return quoteRepository.save(quote);
    }

    public Quote rejectQuote(Long quoteId) {

        Quote quote = getQuoteById(quoteId);

        if (!"EMESSO".equalsIgnoreCase(quote.getStatus())) {
            throw new IllegalStateException(
                    "È possibile rifiutare solamente un preventivo emesso.");
        }

        quote.setStatus("RIFIUTATO");

        return quoteRepository.save(quote);
    }

    // RICALCOLO TOTALI

    public Quote recalculateTotals(Long quoteId) {

        Quote quote = getQuoteById(quoteId);

        return recalculateTotals(
                quoteId,
                quote.getMarginPercentage() != null
                        ? quote.getMarginPercentage()
                        : DEFAULT_MARGIN);
    }

    public Quote recalculateTotals(
            Long quoteId,
            BigDecimal marginPercentage) {

        Quote quote = getQuoteById(quoteId);

        checkDraft(quote);

        if (marginPercentage == null
                || marginPercentage.compareTo(ZERO) < 0
                || marginPercentage.compareTo(ONE_HUNDRED) >= 0) {

            throw new IllegalArgumentException(
                    "Il margine deve essere compreso tra 0 e 100.");
        }

        List<QuoteItem> items =
                quoteItemRepository.findByQuote_Id(quoteId);

        BigDecimal materialCost = ZERO;
        BigDecimal laborCost = ZERO;
        BigDecimal additionalCosts = ZERO;

        for (QuoteItem item : items) {

            materialCost = materialCost.add(
                    safeValue(item.getMaterialCost()));

            laborCost = laborCost.add(
                    safeValue(item.getLaborCost()));

            additionalCosts = additionalCosts
                    .add(safeValue(item.getEnergyCost()))
                    .add(safeValue(item.getAdditionalCosts()));
        }

        BigDecimal industrialCost = materialCost
                .add(laborCost)
                .add(additionalCosts);

        BigDecimal marginMultiplier = BigDecimal.ONE.subtract(
                marginPercentage.divide(
                        ONE_HUNDRED,
                        6,
                        RoundingMode.HALF_UP));

        BigDecimal totalAmount = industrialCost.divide(
                marginMultiplier,
                2,
                RoundingMode.HALF_UP);

        quote.setMaterialCost(materialCost);
        quote.setLaborCost(laborCost);
        quote.setAdditionalCosts(additionalCosts);
        quote.setMarginPercentage(marginPercentage);
        quote.setTotalAmount(totalAmount);

        return quoteRepository.save(quote);
    }

    // VALIDAZIONE

    private void validateStatus(String status) {

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Lo stato del preventivo è obbligatorio.");
        }
    }

    private void validateItemRequest(QuoteItemRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "I dati della riga sono obbligatori.");
        }

        if (request.description() == null
                || request.description().isBlank()) {
            throw new IllegalArgumentException(
                    "La descrizione è obbligatoria.");
        }

        if (request.quantityInGrams() == null
                || request.quantityInGrams().signum() <= 0) {
            throw new IllegalArgumentException(
                    "La quantità deve essere maggiore di zero.");
        }

        validateNonNegative(request.laborCost(), "manodopera");
        validateNonNegative(request.energyCost(), "energia");
        validateNonNegative(request.additionalCosts(), "costi aggiuntivi");
    }

    private void validateNonNegative(
            BigDecimal value,
            String description) {

        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException(
                    "Il costo di " + description
                            + " deve essere maggiore o uguale a zero.");
        }
    }

    private void checkDraft(Quote quote) {

        if (!"BOZZA".equalsIgnoreCase(quote.getStatus())) {
            throw new IllegalStateException(
                    "È possibile modificare solamente i preventivi in bozza.");
        }
    }

    private BigDecimal safeValue(BigDecimal value) {
        return value != null ? value : ZERO;
    }

    // CONVERSIONE DTO

    private QuoteItemResponseDTO toItemResponse(QuoteItem item) {

        Long materialId = null;
        String materialName = null;

        if (item.getMaterial() != null) {
            materialId = item.getMaterial().getId();
            materialName = item.getMaterial().getName();
        }

        return new QuoteItemResponseDTO(
                item.getId(),
                item.getDescription(),
                materialId,
                materialName,
                item.getMetalSymbol(),
                item.getQuantityInGrams(),
                item.getAppliedPricePerGram(),
                item.getMaterialSurchargePercentage(),
                item.getPriceTimestamp(),
                item.getMaterialCost(),
                item.getLaborCost(),
                item.getEnergyCost(),
                item.getAdditionalCosts(),
                item.getTotalCost());
    }

    private QuoteResponseDTO toQuoteResponse(Quote quote) {

        List<QuoteItemResponseDTO> items =
                quoteItemRepository.findByQuote_Id(quote.getId())
                        .stream()
                        .map(this::toItemResponse)
                        .toList();

        Customer customer = quote.getCustomer();

        String customerName = null;
        Long customerId = null;

        if (customer != null) {

            customerId = customer.getId();

            if (customer.getCompanyName() != null
                    && !customer.getCompanyName().isBlank()) {

                customerName = customer.getCompanyName();

            } else {

                customerName = (
                        (customer.getFirstName() != null
                                ? customer.getFirstName() : "")
                        + " "
                        + (customer.getLastName() != null
                                ? customer.getLastName() : "")
                ).trim();
            }
        }

        return new QuoteResponseDTO(
                quote.getId(),
                quote.getQuoteNumber(),
                quote.getCreatedAt(),
                quote.getValidUntil(),
                quote.getStatus(),
                customerId,
                customerName,
                quote.getMaterialCost(),
                quote.getLaborCost(),
                quote.getAdditionalCosts(),
                quote.getMarginPercentage(),
                quote.getTotalAmount(),
                items);
    }
}

