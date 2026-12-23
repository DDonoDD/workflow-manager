package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import it.workflowmanager.entity.Material;
import it.workflowmanager.repository.MaterialRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;

    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    public List<Material> getAllMaterials() {
        return materialRepository.findAll();
    }

    public Material getMaterialById(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Materiale non trovato con ID: " + id));
    }

    public Material createMaterial(Material material) {
        return materialRepository.save(material);
    }

    public Material updateMaterial(Long id, Material materialData) {

        Material material = getMaterialById(id);

        material.setName(materialData.getName());
        material.setDescription(materialData.getDescription());
        material.setMaterialType(materialData.getMaterialType());
        material.setUnitCost(materialData.getUnitCost());
        material.setAvailableQuantity(materialData.getAvailableQuantity());
        material.setUnitOfMeasure(materialData.getUnitOfMeasure());

        return materialRepository.save(material);
    }

    public void deleteMaterial(Long id) {
        Material material = getMaterialById(id);
        materialRepository.delete(material);
    }
}