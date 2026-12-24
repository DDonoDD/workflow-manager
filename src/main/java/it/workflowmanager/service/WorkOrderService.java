package it.workflowmanager.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import it.workflowmanager.entity.WorkOrder;
import it.workflowmanager.entity.Customer;
import it.workflowmanager.repository.WorkOrderRepository;
import it.workflowmanager.repository.CustomerRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
public class WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final CustomerRepository customerRepository;
    private final HolidayService holidayService;

    public WorkOrderService(
            WorkOrderRepository workOrderRepository,
            CustomerRepository customerRepository,
            HolidayService holidayService) {

        this.workOrderRepository = workOrderRepository;
        this.customerRepository = customerRepository;
        this.holidayService = holidayService;
    }

    // CRUD

    public List<WorkOrder> getAllWorkOrders() {
        return workOrderRepository.findAll();
    }

    public WorkOrder getWorkOrderById(Long id) {
        return workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ordine di lavorazione non trovato con ID: " + id));
    }

    public WorkOrder createWorkOrder(WorkOrder workOrder) {

        if (workOrder.getCustomer() != null) {
            Customer customer = customerRepository.findById(workOrder.getCustomer().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Cliente non trovato"));

            workOrder.setCustomer(customer);
        }

        calculateDeliveryDate(workOrder);

        return workOrderRepository.save(workOrder);
    }

    public WorkOrder updateWorkOrder(Long id, WorkOrder workOrderData) {

        WorkOrder workOrder = getWorkOrderById(id);

        workOrder.setOrderNumber(workOrderData.getOrderNumber());
        workOrder.setOrderDate(workOrderData.getOrderDate());
        workOrder.setWorkingDays(workOrderData.getWorkingDays());
        workOrder.setStatus(workOrderData.getStatus());
        workOrder.setTotalAmount(workOrderData.getTotalAmount());

        if (workOrderData.getCustomer() != null) {
            Customer customer = customerRepository.findById(workOrderData.getCustomer().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Cliente non trovato"));

            workOrder.setCustomer(customer);
        }

        calculateDeliveryDate(workOrder);

        return workOrderRepository.save(workOrder);
    }

    public void deleteWorkOrder(Long id) {
        WorkOrder workOrder = getWorkOrderById(id);
        workOrderRepository.delete(workOrder);
    }

    // CALCOLO AUTOMATICO DATA DI CONSEGNA

    private void calculateDeliveryDate(WorkOrder workOrder) {

        LocalDate orderDate = workOrder.getOrderDate();
        Integer workingDays = workOrder.getWorkingDays();

        if (orderDate == null) {
            throw new IllegalArgumentException(
                    "La data dell'ordine è obbligatoria.");
        }

        if (workingDays == null) {
            throw new IllegalArgumentException(
                    "I giorni lavorativi sono obbligatori.");
        }

        LocalDate deliveryDate = holidayService.calculateDeliveryDate(
                orderDate,
                workingDays
        );

        workOrder.setDeliveryDate(deliveryDate);
    }

    // RICERCHE E FILTRI

    public List<WorkOrder> searchByOrderNumber(String orderNumber) {
        return workOrderRepository.findByOrderNumberContainingIgnoreCase(orderNumber);
    }

    public List<WorkOrder> getWorkOrdersByStatus(String status) {
        return workOrderRepository.findByStatusIgnoreCase(status);
    }

    public List<WorkOrder> getWorkOrdersByCustomer(Long customerId) {
        return workOrderRepository.findByCustomer_Id(customerId);
    }

    public List<WorkOrder> getWorkOrdersByOrderDateRange(
            LocalDate startDate, LocalDate endDate) {
        return workOrderRepository.findByOrderDateBetween(startDate, endDate);
    }

    public List<WorkOrder> getWorkOrdersByDeliveryDateRange(
            LocalDate startDate, LocalDate endDate) {
        return workOrderRepository.findByDeliveryDateBetween(startDate, endDate);
    }

    public List<WorkOrder> getWorkOrdersByStatusAndCustomer(
            String status, Long customerId) {
        return workOrderRepository.findByStatusIgnoreCaseAndCustomer_Id(status, customerId);
    }

    public List<WorkOrder> getWorkOrdersWithMinimumAmount(BigDecimal amount) {
        return workOrderRepository.findByTotalAmountGreaterThanEqual(amount);
    }

    // ORDINAMENTO DINAMICO

    public List<WorkOrder> getWorkOrdersSorted(
            String sortBy, String direction) {

        Set<String> allowedFields = Set.of(
                "orderNumber",
                "orderDate",
                "deliveryDate",
                "status",
                "totalAmount"
        );

        if (!allowedFields.contains(sortBy)) {
            sortBy = "orderDate";
        }

        Sort.Direction sortDirection =
                "asc".equalsIgnoreCase(direction)
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Sort sort = Sort.by(sortDirection, sortBy);

        return workOrderRepository.findAll(sort);
    }

    // AGGREGAZIONI

    public long countWorkOrdersByStatus(String status) {
        return workOrderRepository.countByStatusIgnoreCase(status);
    }

    public BigDecimal getTotalOrderAmount() {
        return workOrderRepository.calculateTotalOrderAmount();
    }

    public BigDecimal getTotalAmountByStatus(String status) {
        return workOrderRepository.calculateTotalAmountByStatus(status);
    }
}