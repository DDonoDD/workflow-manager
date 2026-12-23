package it.workflowmanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import it.workflowmanager.entity.WorkItem;
import it.workflowmanager.service.WorkItemService;

@RestController
public class WorkItemController {

    private final WorkItemService workItemService;

    public WorkItemController(WorkItemService workItemService) {
        this.workItemService = workItemService;
    }

    @GetMapping("/api/work-items")
    public List<WorkItem> getAllWorkItems() {
        return workItemService.getAllWorkItems();
    }

    @GetMapping("/api/work-items/{id}")
    public WorkItem getWorkItemById(@PathVariable Long id) {
        return workItemService.getWorkItemById(id);
    }

    @PostMapping("/api/work-items")
    public WorkItem createWorkItem(@RequestBody WorkItem workItem) {
        return workItemService.createWorkItem(workItem);
    }

    @PutMapping("/api/work-items/{id}")
    public WorkItem updateWorkItem(
            @PathVariable Long id,
            @RequestBody WorkItem workItemData) {
        return workItemService.updateWorkItem(id, workItemData);
    }

    @DeleteMapping("/api/work-items/{id}")
    public void deleteWorkItem(@PathVariable Long id) {
        workItemService.deleteWorkItem(id);
    }
}