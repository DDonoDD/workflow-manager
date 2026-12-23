
package it.workflowmanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import it.workflowmanager.entity.WorkItemMaterial;
import it.workflowmanager.service.WorkItemMaterialService;

@RestController
@RequestMapping("/api/work-item-materials")
public class WorkItemMaterialController {

    private final WorkItemMaterialService workItemMaterialService;

    public WorkItemMaterialController(WorkItemMaterialService workItemMaterialService) {
        this.workItemMaterialService = workItemMaterialService;
    }

    @GetMapping
    public List<WorkItemMaterial> getAllWorkItemMaterials() {
        return workItemMaterialService.getAllWorkItemMaterials();
    }

    @GetMapping("/{id}")
    public WorkItemMaterial getWorkItemMaterialById(@PathVariable Long id) {
        return workItemMaterialService.getWorkItemMaterialById(id);
    }

    @PostMapping
    public WorkItemMaterial createWorkItemMaterial(
            @RequestBody WorkItemMaterial workItemMaterial,
            @RequestParam Long workItemId,
            @RequestParam Long materialId) {

        return workItemMaterialService.createWorkItemMaterial(
                workItemMaterial, workItemId, materialId);
    }

    @PutMapping("/{id}")
    public WorkItemMaterial updateWorkItemMaterial(
            @PathVariable Long id,
            @RequestBody WorkItemMaterial workItemMaterial,
            @RequestParam Long workItemId,
            @RequestParam Long materialId) {

        return workItemMaterialService.updateWorkItemMaterial(
                id, workItemMaterial, workItemId, materialId);
    }

    @DeleteMapping("/{id}")
    public void deleteWorkItemMaterial(@PathVariable Long id) {
        workItemMaterialService.deleteWorkItemMaterial(id);
    }
}
