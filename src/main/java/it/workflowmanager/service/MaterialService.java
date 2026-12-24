
package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.entity.Material;
import it.workflowmanager.exception.ResourceNotFoundException;
import it.workflowmanager.repository.MaterialRepository;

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

    @Transactional
    public Material createMaterial(Material material) {

        validateMaterial(material);

        material.setUnitOfMeasure("g");

        return materialRepository.save(material);
    }

    @Transactional
    public Material updateMaterial(Long id, Material materialData) {

        Material material = getMaterialById(id);

        validateMaterial(materialData);

        material.setName(materialData.getName());
        material.setDescription(materialData.getDescription());
        material.setMaterialType(materialData.getMaterialType());
        material.setUnitCost(materialData.getUnitCost());
        material.setAvailableQuantity(materialData.getAvailableQuantity());
        material.setUnitOfMeasure("g");

        return materialRepository.save(material);
    }

    @Transactional
    public void deleteMaterial(Long id) {
        Material material = getMaterialById(id);
        materialRepository.delete(material);
    }

    private void validateMaterial(Material material) {

        if (material == null) {
            throw new IllegalArgumentException(
                    "I dati del materiale sono obbligatori.");
        }

        if (material.getName() == null
                || material.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Il nome del materiale è obbligatorio.");
        }

        if (material.getUnitCost() == null
                || material.getUnitCost().signum() < 0) {
            throw new IllegalArgumentException(
                    "Il costo del materiale deve essere maggiore o uguale a zero.");
        }

        if (material.getAvailableQuantity() != null
                && material.getAvailableQuantity().signum() < 0) {
            throw new IllegalArgumentException(
                    "La quantità disponibile non può essere negativa.");
        }

        if (material.getUnitOfMeasure() != null
                && !material.getUnitOfMeasure().isBlank()
                && !material.getUnitOfMeasure().equalsIgnoreCase("g")) {
            throw new IllegalArgumentException(
                    "L'unità di misura deve essere espressa in grammi (g).");
        }
    }
}
