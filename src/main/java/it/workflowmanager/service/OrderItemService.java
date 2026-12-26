package it.workflowmanager.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.OrderItemRequestDTO;
import it.workflowmanager.dto.OrderItemResponseDTO;
import it.workflowmanager.entity.OrderItem;
import it.workflowmanager.entity.WorkOrder;
import it.workflowmanager.entity.Product;
import it.workflowmanager.repository.OrderItemRepository;
import it.workflowmanager.repository.WorkOrderRepository;
import it.workflowmanager.repository.ProductRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
@Transactional
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final WorkOrderRepository workOrderRepository;
    private final ProductRepository productRepository;

    public OrderItemService(
            OrderItemRepository orderItemRepository,
            WorkOrderRepository workOrderRepository,
            ProductRepository productRepository) {

        this.orderItemRepository = orderItemRepository;
        this.workOrderRepository = workOrderRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderItemResponseDTO> getAllOrderItems() {
        return orderItemRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderItemResponseDTO getOrderItemById(Long id) {
        return mapToResponseDTO(findOrderItem(id));
    }

    // CREAZIONE RIGA ORDINE

    public OrderItemResponseDTO createOrderItem(OrderItemRequestDTO request) {

        validateQuantity(request.quantity());

        WorkOrder workOrder = workOrderRepository.findById(request.workOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ordine di lavorazione non trovato con ID: "
                                + request.workOrderId()));

        Product product = findActiveProduct(request.productId());

        OrderItem orderItem = new OrderItem();

        orderItem.setQuantity(request.quantity());
        orderItem.setUnitPrice(product.getPrice());
        orderItem.setSubtotal(
                calculateSubtotal(request.quantity(), product.getPrice()));

        orderItem.setWorkOrder(workOrder);
        orderItem.setProduct(product);

        OrderItem saved = orderItemRepository.save(orderItem);

        recalculateWorkOrderTotal(workOrder.getId());

        return mapToResponseDTO(saved);
    }

    // AGGIORNAMENTO RIGA ORDINE

    public OrderItemResponseDTO updateOrderItem(
            Long id,
            OrderItemRequestDTO request) {

        validateQuantity(request.quantity());

        OrderItem orderItem = findOrderItem(id);

        Long previousWorkOrderId = orderItem.getWorkOrder().getId();

        WorkOrder workOrder = workOrderRepository.findById(request.workOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ordine di lavorazione non trovato con ID: "
                                + request.workOrderId()));

        Product product = findActiveProduct(request.productId());

        orderItem.setQuantity(request.quantity());
        orderItem.setUnitPrice(product.getPrice());

        orderItem.setSubtotal(
                calculateSubtotal(request.quantity(), product.getPrice()));

        orderItem.setWorkOrder(workOrder);
        orderItem.setProduct(product);

        OrderItem updated = orderItemRepository.save(orderItem);

        // Aggiorna il totale dell'ordine precedente
        recalculateWorkOrderTotal(previousWorkOrderId);

        // Aggiorna anche il nuovo ordine, se diverso
        if (!previousWorkOrderId.equals(workOrder.getId())) {
            recalculateWorkOrderTotal(workOrder.getId());
        }

        return mapToResponseDTO(updated);
    }

    // ELIMINAZIONE RIGA ORDINE

    public void deleteOrderItem(Long id) {

        OrderItem orderItem = findOrderItem(id);

        Long workOrderId = orderItem.getWorkOrder().getId();

        orderItemRepository.delete(orderItem);

        recalculateWorkOrderTotal(workOrderId);
    }

    // RICALCOLO AUTOMATICO TOTALE ORDINE

    private void recalculateWorkOrderTotal(Long workOrderId) {

        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ordine di lavorazione non trovato con ID: "
                                + workOrderId));

        BigDecimal totalAmount =
                orderItemRepository.calculateTotalByWorkOrderId(workOrderId);

        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }

        workOrder.setTotalAmount(
                totalAmount.setScale(2, RoundingMode.HALF_UP));

        workOrderRepository.save(workOrder);
    }

    // RICERCA RIGA ORDINE

    private OrderItem findOrderItem(Long id) {
        return orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Riga ordine non trovata con ID: " + id));
    }

    // VALIDAZIONE PRODOTTO

    private Product findActiveProduct(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prodotto non trovato con ID: " + productId));

        if (!product.isActive()) {
            throw new IllegalStateException(
                    "Il prodotto selezionato non è attivo.");
        }

        if (product.getPrice() == null
                || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Il prezzo del prodotto non è valido.");
        }

        return product;
    }

    // VALIDAZIONE QUANTITÀ

    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "La quantità deve essere maggiore di zero.");
        }
    }

    // CALCOLO SUBTOTALE

    private BigDecimal calculateSubtotal(
            Integer quantity,
            BigDecimal unitPrice) {

        return unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // MAPPATURA DTO

    private OrderItemResponseDTO mapToResponseDTO(OrderItem orderItem) {

        return new OrderItemResponseDTO(
                orderItem.getId(),
                orderItem.getQuantity(),
                orderItem.getUnitPrice(),
                orderItem.getSubtotal(),
                orderItem.getWorkOrder().getId(),
                orderItem.getWorkOrder().getOrderNumber(),
                orderItem.getProduct().getId(),
                orderItem.getProduct().getName(),
                orderItem.getProduct().getSku()
        );
    }
}