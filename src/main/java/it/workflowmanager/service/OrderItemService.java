package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import it.workflowmanager.entity.OrderItem;
import it.workflowmanager.entity.WorkOrder;
import it.workflowmanager.entity.Product;
import it.workflowmanager.repository.OrderItemRepository;
import it.workflowmanager.repository.WorkOrderRepository;
import it.workflowmanager.repository.ProductRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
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

    public List<OrderItem> getAllOrderItems() {
        return orderItemRepository.findAll();
    }

    public OrderItem getOrderItemById(Long id) {
        return orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Riga ordine non trovata con ID: " + id));
    }

    public OrderItem createOrderItem(OrderItem orderItem) {

        if (orderItem.getWorkOrder() != null) {
            WorkOrder workOrder = workOrderRepository.findById(
                    orderItem.getWorkOrder().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Ordine di lavorazione non trovato"));

            orderItem.setWorkOrder(workOrder);
        }

        if (orderItem.getProduct() != null) {
            Product product = productRepository.findById(
                    orderItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Prodotto non trovato"));

            orderItem.setProduct(product);
        }

        return orderItemRepository.save(orderItem);
    }

    public OrderItem updateOrderItem(Long id, OrderItem orderItemData) {

        OrderItem orderItem = getOrderItemById(id);

        orderItem.setQuantity(orderItemData.getQuantity());
        orderItem.setUnitPrice(orderItemData.getUnitPrice());
        orderItem.setSubtotal(orderItemData.getSubtotal());

        if (orderItemData.getWorkOrder() != null) {
            WorkOrder workOrder = workOrderRepository.findById(
                    orderItemData.getWorkOrder().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Ordine di lavorazione non trovato"));

            orderItem.setWorkOrder(workOrder);
        }

        if (orderItemData.getProduct() != null) {
            Product product = productRepository.findById(
                    orderItemData.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Prodotto non trovato"));

            orderItem.setProduct(product);
        }

        return orderItemRepository.save(orderItem);
    }

    public void deleteOrderItem(Long id) {
        OrderItem orderItem = getOrderItemById(id);
        orderItemRepository.delete(orderItem);
    }
}