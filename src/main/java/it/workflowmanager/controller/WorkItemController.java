package it.workflowmanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import it.workflowmanager.dto.WorkItemResponseDTO;
import it.workflowmanager.dto.PlatingWorkItemRequestDTO;
import it.workflowmanager.dto.QualityControlWorkItemRequestDTO;
import it.workflowmanager.service.WorkItemService;

@RestController
@RequestMapping("/api/work-items")
public class WorkItemController {

    private final WorkItemService workItemService;

    public WorkItemController(WorkItemService workItemService) {
        this.workItemService = workItemService;
    }

    // GET ALL
    @GetMapping
    public List<WorkItemResponseDTO> getAllWorkItems() {
        return workItemService.getAllWorkItems();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public WorkItemResponseDTO getWorkItemById(@PathVariable Long id) {
        return workItemService.getWorkItemById(id);
    }

    // CREATE PLATING
    @PostMapping("/plating")
    public WorkItemResponseDTO createPlatingWorkItem(
            @Valid @RequestBody PlatingWorkItemRequestDTO request) {

        return workItemService.createPlatingWorkItem(request);
    }

    // CREATE QUALITY CONTROL
    @PostMapping("/quality-control")
    public WorkItemResponseDTO createQualityControlWorkItem(
            @Valid @RequestBody QualityControlWorkItemRequestDTO request) {

        return workItemService.createQualityControlWorkItem(request);
    }

    // UPDATE PLATING
    @PutMapping("/{id}/plating")
    public WorkItemResponseDTO updatePlatingWorkItem(
            @PathVariable Long id,
            @Valid @RequestBody PlatingWorkItemRequestDTO request) {

        return workItemService.updatePlatingWorkItem(id, request);
    }

    // UPDATE QUALITY CONTROL
    @PutMapping("/{id}/quality-control")
    public WorkItemResponseDTO updateQualityControlWorkItem(
            @PathVariable Long id,
            @Valid @RequestBody QualityControlWorkItemRequestDTO request) {

        return workItemService.updateQualityControlWorkItem(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void deleteWorkItem(@PathVariable Long id) {
        workItemService.deleteWorkItem(id);
    }
}