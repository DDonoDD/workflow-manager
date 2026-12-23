package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import it.workflowmanager.entity.WorkItem;
import it.workflowmanager.entity.WorkOrder;
import it.workflowmanager.repository.WorkItemRepository;
import it.workflowmanager.repository.WorkOrderRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
public class WorkItemService {

    private final WorkItemRepository workItemRepository;
    private final WorkOrderRepository workOrderRepository;

    public WorkItemService(
            WorkItemRepository workItemRepository,
            WorkOrderRepository workOrderRepository) {
        this.workItemRepository = workItemRepository;
        this.workOrderRepository = workOrderRepository;
    }

    public List<WorkItem> getAllWorkItems() {
        return workItemRepository.findAll();
    }

    public WorkItem getWorkItemById(Long id) {
        return workItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lavorazione non trovata con ID: " + id));
    }

    public WorkItem createWorkItem(WorkItem workItem) {

        if (workItem.getWorkOrder() != null) {
            WorkOrder workOrder = workOrderRepository
                    .findById(workItem.getWorkOrder().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Ordine di lavorazione non trovato"));

            workItem.setWorkOrder(workOrder);
        }

        return workItemRepository.save(workItem);
    }

    public WorkItem updateWorkItem(Long id, WorkItem workItemData) {

        WorkItem workItem = getWorkItemById(id);

        workItem.setDescription(workItemData.getDescription());
        workItem.setTreatmentType(workItemData.getTreatmentType());
        workItem.setStatus(workItemData.getStatus());
        workItem.setStartDate(workItemData.getStartDate());
        workItem.setCompletionDate(workItemData.getCompletionDate());
        workItem.setCost(workItemData.getCost());

        if (workItemData.getWorkOrder() != null) {
            WorkOrder workOrder = workOrderRepository
                    .findById(workItemData.getWorkOrder().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Ordine di lavorazione non trovato"));

            workItem.setWorkOrder(workOrder);
        }

        return workItemRepository.save(workItem);
    }

    public void deleteWorkItem(Long id) {
        WorkItem workItem = getWorkItemById(id);
        workItemRepository.delete(workItem);
    }
}