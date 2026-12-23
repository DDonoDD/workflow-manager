package it.workflowmanager.service;

import java.util.List;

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

    public WorkOrderService(
            WorkOrderRepository workOrderRepository,
            CustomerRepository customerRepository) {
        this.workOrderRepository = workOrderRepository;
        this.customerRepository = customerRepository;
    }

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

        return workOrderRepository.save(workOrder);
    }

    public WorkOrder updateWorkOrder(Long id, WorkOrder workOrderData) {

        WorkOrder workOrder = getWorkOrderById(id);

        workOrder.setOrderNumber(workOrderData.getOrderNumber());
        workOrder.setOrderDate(workOrderData.getOrderDate());
        workOrder.setDeliveryDate(workOrderData.getDeliveryDate());
        workOrder.setStatus(workOrderData.getStatus());
        workOrder.setTotalAmount(workOrderData.getTotalAmount());

        if (workOrderData.getCustomer() != null) {
            Customer customer = customerRepository.findById(workOrderData.getCustomer().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Cliente non trovato"));

            workOrder.setCustomer(customer);
        }

        return workOrderRepository.save(workOrder);
    }

    public void deleteWorkOrder(Long id) {
        WorkOrder workOrder = getWorkOrderById(id);
        workOrderRepository.delete(workOrder);
    }
}