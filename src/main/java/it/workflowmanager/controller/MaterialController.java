package it.workflowmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import it.workflowmanager.entity.Material;
import it.workflowmanager.service.MaterialService;
import jakarta.validation.Valid;

@RestController
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping("/api/materials")
    public List<Material> getAllMaterials() {
        return materialService.getAllMaterials();
    }

    @GetMapping("/api/materials/{id}")
    public Material getMaterialById(@PathVariable Long id) {
        return materialService.getMaterialById(id);
    }

    @PostMapping("/api/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public Material createMaterial(@Valid @RequestBody Material material) {
        return materialService.createMaterial(material);
    }

    @PutMapping("/api/materials/{id}")
    public Material updateMaterial(
            @PathVariable Long id,
            @Valid @RequestBody Material materialData) {
        return materialService.updateMaterial(id, materialData);
    }

    @DeleteMapping("/api/materials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMaterial(@PathVariable Long id) {
        materialService.deleteMaterial(id);
    }
}