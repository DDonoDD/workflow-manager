package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.WorkItemMaterialRequestDTO;
import it.workflowmanager.dto.WorkItemMaterialResponseDTO;
import it.workflowmanager.entity.WorkItemMaterial;
import it.workflowmanager.repository.WorkItemMaterialRepository;
import it.workflowmanager.repository.WorkItemRepository;
import it.workflowmanager.repository.MaterialRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
@Transactional
public class WorkItemMaterialService {

    private final WorkItemMaterialRepository workItemMaterialRepository;
    private final WorkItemRepository workItemRepository;
    private final MaterialRepository materialRepository;

    public WorkItemMaterialService(
            WorkItemMaterialRepository workItemMaterialRepository,
            WorkItemRepository workItemRepository,
            MaterialRepository materialRepository) {

        this.workItemMaterialRepository = workItemMaterialRepository;
        this.workItemRepository = workItemRepository;
        this.materialRepository = materialRepository;
    }

    @Transactional(readOnly = true)
    public List<WorkItemMaterialResponseDTO> getAllWorkItemMaterials() {
        return workItemMaterialRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkItemMaterialResponseDTO getWorkItemMaterialById(Long id) {
        return mapToResponseDTO(findWorkItemMaterial(id));
    }

    public WorkItemMaterialResponseDTO createWorkItemMaterial(
            WorkItemMaterialRequestDTO request) {

        var workItem = workItemRepository.findById(request.workItemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lavorazione non trovata con ID: " + request.workItemId()));

        var material = materialRepository.findById(request.materialId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Materiale non trovato con ID: " + request.materialId()));

        WorkItemMaterial workItemMaterial = new WorkItemMaterial();

        workItemMaterial.setQuantityUsed(request.quantityUsed());
        workItemMaterial.setWorkItem(workItem);
        workItemMaterial.setMaterial(material);

        WorkItemMaterial saved = workItemMaterialRepository.save(workItemMaterial);

        return mapToResponseDTO(saved);
    }

    public WorkItemMaterialResponseDTO updateWorkItemMaterial(
            Long id,
            WorkItemMaterialRequestDTO request) {

        WorkItemMaterial existing = findWorkItemMaterial(id);

        var workItem = workItemRepository.findById(request.workItemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lavorazione non trovata con ID: " + request.workItemId()));

        var material = materialRepository.findById(request.materialId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Materiale non trovato con ID: " + request.materialId()));

        existing.setQuantityUsed(request.quantityUsed());
        existing.setWorkItem(workItem);
        existing.setMaterial(material);

        WorkItemMaterial updated = workItemMaterialRepository.save(existing);

        return mapToResponseDTO(updated);
    }

    public void deleteWorkItemMaterial(Long id) {
        WorkItemMaterial existing = findWorkItemMaterial(id);
        workItemMaterialRepository.delete(existing);
    }

    private WorkItemMaterial findWorkItemMaterial(Long id) {
        return workItemMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Consumo materiale non trovato con ID: " + id));
    }

    private WorkItemMaterialResponseDTO mapToResponseDTO(
            WorkItemMaterial item) {

        return new WorkItemMaterialResponseDTO(
                item.getId(),
                item.getQuantityUsed(),
                item.getWorkItem().getId(),
                item.getWorkItem().getDescription(),
                item.getMaterial().getId(),
                item.getMaterial().getName(),
                item.getMaterial().getUnitOfMeasure()
        );
    }
}