
package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import it.workflowmanager.entity.WorkItemMaterial;
import it.workflowmanager.repository.WorkItemMaterialRepository;
import it.workflowmanager.repository.WorkItemRepository;
import it.workflowmanager.repository.MaterialRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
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

    public List<WorkItemMaterial> getAllWorkItemMaterials() {
        return workItemMaterialRepository.findAll();
    }

    public WorkItemMaterial getWorkItemMaterialById(Long id) {
        return workItemMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Consumo materiale non trovato con ID: " + id));
    }

    public WorkItemMaterial createWorkItemMaterial(
            WorkItemMaterial workItemMaterial,
            Long workItemId,
            Long materialId) {

        var workItem = workItemRepository.findById(workItemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lavorazione non trovata con ID: " + workItemId));

        var material = materialRepository.findById(materialId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Materiale non trovato con ID: " + materialId));

        workItemMaterial.setWorkItem(workItem);
        workItemMaterial.setMaterial(material);

        return workItemMaterialRepository.save(workItemMaterial);
    }

    public WorkItemMaterial updateWorkItemMaterial(
            Long id,
            WorkItemMaterial updatedWorkItemMaterial,
            Long workItemId,
            Long materialId) {

        WorkItemMaterial existing = getWorkItemMaterialById(id);

        var workItem = workItemRepository.findById(workItemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lavorazione non trovata con ID: " + workItemId));

        var material = materialRepository.findById(materialId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Materiale non trovato con ID: " + materialId));

        existing.setQuantityUsed(updatedWorkItemMaterial.getQuantityUsed());
        existing.setWorkItem(workItem);
        existing.setMaterial(material);

        return workItemMaterialRepository.save(existing);
    }

    public void deleteWorkItemMaterial(Long id) {
        WorkItemMaterial existing = getWorkItemMaterialById(id);
        workItemMaterialRepository.delete(existing);
    }
}
