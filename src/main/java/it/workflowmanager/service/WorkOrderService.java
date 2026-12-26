package it.workflowmanager.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.WorkOrderRequestDTO;
import it.workflowmanager.dto.WorkOrderResponseDTO;
import it.workflowmanager.entity.WorkOrder;
import it.workflowmanager.entity.Customer;
import it.workflowmanager.repository.WorkOrderRepository;
import it.workflowmanager.repository.CustomerRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
@Transactional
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

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getAllWorkOrders() {
        return workOrderRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkOrderResponseDTO getWorkOrderById(Long id) {
        return mapToResponseDTO(findWorkOrder(id));
    }

    public WorkOrderResponseDTO createWorkOrder(WorkOrderRequestDTO request) {

        Customer customer = findCustomer(request.customerId());

        WorkOrder workOrder = new WorkOrder();

        workOrder.setOrderNumber(request.orderNumber());
        workOrder.setOrderDate(request.orderDate());
        workOrder.setWorkingDays(request.workingDays());
        workOrder.setStatus(request.status());
        workOrder.setTotalAmount(BigDecimal.ZERO);
        workOrder.setCustomer(customer);

        calculateDeliveryDate(workOrder);

        WorkOrder saved = workOrderRepository.save(workOrder);

        return mapToResponseDTO(saved);
    }

    public WorkOrderResponseDTO updateWorkOrder(
            Long id,
            WorkOrderRequestDTO request) {

        WorkOrder workOrder = findWorkOrder(id);

        Customer customer = findCustomer(request.customerId());

        workOrder.setOrderNumber(request.orderNumber());
        workOrder.setOrderDate(request.orderDate());
        workOrder.setWorkingDays(request.workingDays());
        workOrder.setStatus(request.status());
        workOrder.setCustomer(customer);

        // totalAmount non viene modificato:
        // è gestito automaticamente dalle righe dell'ordine.

        calculateDeliveryDate(workOrder);

        WorkOrder updated = workOrderRepository.save(workOrder);

        return mapToResponseDTO(updated);
    }

    public void deleteWorkOrder(Long id) {
        WorkOrder workOrder = findWorkOrder(id);
        workOrderRepository.delete(workOrder);
    }

    // RICERCA ENTITÀ

    private WorkOrder findWorkOrder(Long id) {
        return workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ordine di lavorazione non trovato con ID: " + id));
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente non trovato con ID: " + customerId));
    }

    // CALCOLO AUTOMATICO DATA DI CONSEGNA

    private void calculateDeliveryDate(WorkOrder workOrder) {

        LocalDate orderDate = workOrder.getOrderDate();
        Integer workingDays = workOrder.getWorkingDays();

        if (orderDate == null) {
            throw new IllegalArgumentException(
                    "La data dell'ordine è obbligatoria.");
        }

        if (workingDays == null || workingDays <= 0) {
            throw new IllegalArgumentException(
                    "I giorni lavorativi devono essere maggiori di zero.");
        }

        LocalDate deliveryDate = holidayService.calculateDeliveryDate(
                orderDate,
                workingDays
        );

        workOrder.setDeliveryDate(deliveryDate);
    }

    // RICERCHE E FILTRI

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> searchByOrderNumber(String orderNumber) {
        return workOrderRepository
                .findByOrderNumberContainingIgnoreCase(orderNumber)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getWorkOrdersByStatus(String status) {
        return workOrderRepository.findByStatusIgnoreCase(status)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getWorkOrdersByCustomer(Long customerId) {
        return workOrderRepository.findByCustomer_Id(customerId)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getWorkOrdersByOrderDateRange(
            LocalDate startDate, LocalDate endDate) {
        return workOrderRepository.findByOrderDateBetween(startDate, endDate)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getWorkOrdersByDeliveryDateRange(
            LocalDate startDate, LocalDate endDate) {
        return workOrderRepository.findByDeliveryDateBetween(startDate, endDate)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getWorkOrdersByStatusAndCustomer(
            String status, Long customerId) {
        return workOrderRepository
                .findByStatusIgnoreCaseAndCustomer_Id(status, customerId)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getWorkOrdersWithMinimumAmount(
            BigDecimal amount) {
        return workOrderRepository.findByTotalAmountGreaterThanEqual(amount)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // ORDINAMENTO DINAMICO

    @Transactional(readOnly = true)
    public List<WorkOrderResponseDTO> getWorkOrdersSorted(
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

        return workOrderRepository.findAll(sort)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // AGGREGAZIONI

    @Transactional(readOnly = true)
    public long countWorkOrdersByStatus(String status) {
        return workOrderRepository.countByStatusIgnoreCase(status);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalOrderAmount() {
        return workOrderRepository.calculateTotalOrderAmount();
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalAmountByStatus(String status) {
        return workOrderRepository.calculateTotalAmountByStatus(status);
    }

    // MAPPATURA DTO

    private WorkOrderResponseDTO mapToResponseDTO(WorkOrder workOrder) {

        Customer customer = workOrder.getCustomer();

        return new WorkOrderResponseDTO(
                workOrder.getId(),
                workOrder.getOrderNumber(),
                workOrder.getOrderDate(),
                workOrder.getDeliveryDate(),
                workOrder.getWorkingDays(),
                workOrder.getStatus(),
                workOrder.getTotalAmount(),
                customer != null ? customer.getId() : null,
                customer != null ? customer.getFirstName() : null,
                customer != null ? customer.getLastName() : null,
                customer != null ? customer.getCompanyName() : null
        );
    }
}