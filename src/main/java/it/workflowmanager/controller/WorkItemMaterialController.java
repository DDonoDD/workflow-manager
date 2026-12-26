package it.workflowmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import it.workflowmanager.dto.WorkItemMaterialRequestDTO;
import it.workflowmanager.dto.WorkItemMaterialResponseDTO;
import it.workflowmanager.service.WorkItemMaterialService;

@RestController
@RequestMapping("/api/work-item-materials")
public class WorkItemMaterialController {

    private final WorkItemMaterialService workItemMaterialService;

    public WorkItemMaterialController(
            WorkItemMaterialService workItemMaterialService) {
        this.workItemMaterialService = workItemMaterialService;
    }

    @GetMapping
    public List<WorkItemMaterialResponseDTO> getAllWorkItemMaterials() {
        return workItemMaterialService.getAllWorkItemMaterials();
    }

    @GetMapping("/{id}")
    public WorkItemMaterialResponseDTO getWorkItemMaterialById(
            @PathVariable Long id) {
        return workItemMaterialService.getWorkItemMaterialById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkItemMaterialResponseDTO createWorkItemMaterial(
            @Valid @RequestBody WorkItemMaterialRequestDTO request) {
        return workItemMaterialService.createWorkItemMaterial(request);
    }

    @PutMapping("/{id}")
    public WorkItemMaterialResponseDTO updateWorkItemMaterial(
            @PathVariable Long id,
            @Valid @RequestBody WorkItemMaterialRequestDTO request) {
        return workItemMaterialService.updateWorkItemMaterial(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorkItemMaterial(@PathVariable Long id) {
        workItemMaterialService.deleteWorkItemMaterial(id);
    }
}