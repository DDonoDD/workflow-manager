package it.workflowmanager.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import it.workflowmanager.entity.WorkOrder;
import it.workflowmanager.service.WorkOrderService;

@RestController
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    // CRUD

    @GetMapping("/api/work-orders")
    public List<WorkOrder> getAllWorkOrders() {
        return workOrderService.getAllWorkOrders();
    }

    @GetMapping("/api/work-orders/{id}")
    public WorkOrder getWorkOrderById(@PathVariable Long id) {
        return workOrderService.getWorkOrderById(id);
    }

    @PostMapping("/api/work-orders")
    public WorkOrder createWorkOrder(@RequestBody WorkOrder workOrder) {
        return workOrderService.createWorkOrder(workOrder);
    }

    @PutMapping("/api/work-orders/{id}")
    public WorkOrder updateWorkOrder(
            @PathVariable Long id,
            @RequestBody WorkOrder workOrderData) {
        return workOrderService.updateWorkOrder(id, workOrderData);
    }

    @DeleteMapping("/api/work-orders/{id}")
    public void deleteWorkOrder(@PathVariable Long id) {
        workOrderService.deleteWorkOrder(id);
    }

    // RICERCHE E FILTRI

    @GetMapping("/api/work-orders/search")
    public List<WorkOrder> searchByOrderNumber(
            @RequestParam String orderNumber) {
        return workOrderService.searchByOrderNumber(orderNumber);
    }

    @GetMapping("/api/work-orders/by-status")
    public List<WorkOrder> getWorkOrdersByStatus(
            @RequestParam String status) {
        return workOrderService.getWorkOrdersByStatus(status);
    }

    @GetMapping("/api/work-orders/by-customer/{customerId}")
    public List<WorkOrder> getWorkOrdersByCustomer(
            @PathVariable Long customerId) {
        return workOrderService.getWorkOrdersByCustomer(customerId);
    }

    @GetMapping("/api/work-orders/by-order-date")
    public List<WorkOrder> getWorkOrdersByOrderDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return workOrderService.getWorkOrdersByOrderDateRange(startDate, endDate);
    }

    @GetMapping("/api/work-orders/by-delivery-date")
    public List<WorkOrder> getWorkOrdersByDeliveryDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return workOrderService.getWorkOrdersByDeliveryDateRange(startDate, endDate);
    }

    @GetMapping("/api/work-orders/search-by-status-and-customer")
    public List<WorkOrder> getWorkOrdersByStatusAndCustomer(
            @RequestParam String status,
            @RequestParam Long customerId) {
        return workOrderService.getWorkOrdersByStatusAndCustomer(status, customerId);
    }

    @GetMapping("/api/work-orders/minimum-amount")
    public List<WorkOrder> getWorkOrdersWithMinimumAmount(
            @RequestParam BigDecimal amount) {
        return workOrderService.getWorkOrdersWithMinimumAmount(amount);
    }

    // ORDINAMENTO DINAMICO

    @GetMapping("/api/work-orders/sorted")
    public List<WorkOrder> getWorkOrdersSorted(
            @RequestParam(defaultValue = "orderDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return workOrderService.getWorkOrdersSorted(sortBy, direction);
    }

    // AGGREGAZIONI E STATISTICHE

    @GetMapping("/api/work-orders/statistics/count-by-status")
    public long countWorkOrdersByStatus(
            @RequestParam String status) {
        return workOrderService.countWorkOrdersByStatus(status);
    }

    @GetMapping("/api/work-orders/statistics/total-amount")
    public BigDecimal getTotalOrderAmount() {
        return workOrderService.getTotalOrderAmount();
    }

    @GetMapping("/api/work-orders/statistics/total-amount-by-status")
    public BigDecimal getTotalAmountByStatus(
            @RequestParam String status) {
        return workOrderService.getTotalAmountByStatus(status);
    }
}