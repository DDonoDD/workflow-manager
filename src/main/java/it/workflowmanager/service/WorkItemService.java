package it.workflowmanager.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.WorkItemResponseDTO;
import it.workflowmanager.dto.PlatingWorkItemRequestDTO;
import it.workflowmanager.dto.QualityControlWorkItemRequestDTO;

import it.workflowmanager.entity.WorkItem;
import it.workflowmanager.entity.WorkOrder;
import it.workflowmanager.entity.PlatingWorkItem;
import it.workflowmanager.entity.QualityControlWorkItem;

import it.workflowmanager.repository.WorkItemRepository;
import it.workflowmanager.repository.WorkOrderRepository;

import it.workflowmanager.exception.ResourceNotFoundException;

@Service
@Transactional
public class WorkItemService {

    private final WorkItemRepository workItemRepository;
    private final WorkOrderRepository workOrderRepository;

    public WorkItemService(
            WorkItemRepository workItemRepository,
            WorkOrderRepository workOrderRepository) {

        this.workItemRepository = workItemRepository;
        this.workOrderRepository = workOrderRepository;
    }

    // =========================
    // GET
    // =========================

    @Transactional(readOnly = true)
    public List<WorkItemResponseDTO> getAllWorkItems() {

        return workItemRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkItemResponseDTO getWorkItemById(Long id) {

        WorkItem workItem = findWorkItem(id);

        return mapToResponseDTO(workItem);
    }

    // =========================
    // CREATE PLATING WORK ITEM
    // =========================

    public WorkItemResponseDTO createPlatingWorkItem(
            PlatingWorkItemRequestDTO request) {

        WorkOrder workOrder = findWorkOrder(request.workOrderId());

        PlatingWorkItem workItem = new PlatingWorkItem();

        workItem.setDescription(request.description());
        workItem.setTreatmentType(request.treatmentType());
        workItem.setStatus(request.status());
        workItem.setStartDate(request.startDate());
        workItem.setCompletionDate(request.completionDate());
        workItem.setCost(request.cost());
        workItem.setWorkOrder(workOrder);

        workItem.setMetalType(request.metalType());
        workItem.setThickness(request.thickness());

        return mapToResponseDTO(workItemRepository.save(workItem));
    }

    // =========================
    // CREATE QUALITY CONTROL
    // =========================

    public WorkItemResponseDTO createQualityControlWorkItem(
            QualityControlWorkItemRequestDTO request) {

        WorkOrder workOrder = findWorkOrder(request.workOrderId());

        QualityControlWorkItem workItem = new QualityControlWorkItem();

        workItem.setDescription(request.description());
        workItem.setTreatmentType(request.treatmentType());
        workItem.setStatus(request.status());
        workItem.setStartDate(request.startDate());
        workItem.setCompletionDate(request.completionDate());
        workItem.setCost(request.cost());
        workItem.setWorkOrder(workOrder);

        workItem.setInspectionResult(request.inspectionResult());
        workItem.setInspectorName(request.inspectorName());
        workItem.setNotes(request.notes());

        return mapToResponseDTO(workItemRepository.save(workItem));
    }

    // =========================
    // UPDATE PLATING WORK ITEM
    // =========================

    public WorkItemResponseDTO updatePlatingWorkItem(
            Long id,
            PlatingWorkItemRequestDTO request) {

        WorkItem existing = findWorkItem(id);

        if (!(existing instanceof PlatingWorkItem workItem)) {
            throw new IllegalArgumentException(
                    "La lavorazione indicata non è una lavorazione galvanica.");
        }

        WorkOrder workOrder = findWorkOrder(request.workOrderId());

        workItem.setDescription(request.description());
        workItem.setTreatmentType(request.treatmentType());
        workItem.setStatus(request.status());
        workItem.setStartDate(request.startDate());
        workItem.setCompletionDate(request.completionDate());
        workItem.setCost(request.cost());
        workItem.setWorkOrder(workOrder);

        workItem.setMetalType(request.metalType());
        workItem.setThickness(request.thickness());

        return mapToResponseDTO(workItemRepository.save(workItem));
    }

    // =========================
    // UPDATE QUALITY CONTROL
    // =========================

    public WorkItemResponseDTO updateQualityControlWorkItem(
            Long id,
            QualityControlWorkItemRequestDTO request) {

        WorkItem existing = findWorkItem(id);

        if (!(existing instanceof QualityControlWorkItem workItem)) {
            throw new IllegalArgumentException(
                    "La lavorazione indicata non è un controllo qualità.");
        }

        WorkOrder workOrder = findWorkOrder(request.workOrderId());

        workItem.setDescription(request.description());
        workItem.setTreatmentType(request.treatmentType());
        workItem.setStatus(request.status());
        workItem.setStartDate(request.startDate());
        workItem.setCompletionDate(request.completionDate());
        workItem.setCost(request.cost());
        workItem.setWorkOrder(workOrder);

        workItem.setInspectionResult(request.inspectionResult());
        workItem.setInspectorName(request.inspectorName());
        workItem.setNotes(request.notes());

        return mapToResponseDTO(workItemRepository.save(workItem));
    }

    // =========================
    // DELETE
    // =========================

    public void deleteWorkItem(Long id) {

        WorkItem workItem = findWorkItem(id);

        workItemRepository.delete(workItem);
    }

    // =========================
    // PRIVATE METHODS
    // =========================

    private WorkItem findWorkItem(Long id) {

        return workItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lavorazione non trovata con ID: " + id));
    }

    private WorkOrder findWorkOrder(Long id) {

        return workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ordine di lavorazione non trovato"));
    }

    // =========================
    // ENTITY TO DTO
    // =========================

    private WorkItemResponseDTO mapToResponseDTO(WorkItem workItem) {

        String workItemType = "WORK_ITEM";

        String metalType = null;
        BigDecimal thickness = null;

        String inspectionResult = null;
        String inspectorName = null;
        String notes = null;

        if (workItem instanceof PlatingWorkItem plating) {

            workItemType = "PLATING";
            metalType = plating.getMetalType();
            thickness = plating.getThickness();

        } else if (workItem instanceof QualityControlWorkItem quality) {

            workItemType = "QUALITY_CONTROL";
            inspectionResult = quality.getInspectionResult();
            inspectorName = quality.getInspectorName();
            notes = quality.getNotes();
        }

        WorkOrder order = workItem.getWorkOrder();

        return new WorkItemResponseDTO(
                workItem.getId(),
                workItemType,
                workItem.getDescription(),
                workItem.getTreatmentType(),
                workItem.getStatus(),
                workItem.getStartDate(),
                workItem.getCompletionDate(),
                workItem.getCost(),
                order != null ? order.getId() : null,
                order != null ? order.getOrderNumber() : null,
                metalType,
                thickness,
                inspectionResult,
                inspectorName,
                notes
        );
    }
}