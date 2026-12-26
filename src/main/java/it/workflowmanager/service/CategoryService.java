package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.CategoryRequestDTO;
import it.workflowmanager.dto.CategoryResponseDTO;
import it.workflowmanager.entity.Category;
import it.workflowmanager.exception.ResourceNotFoundException;
import it.workflowmanager.repository.CategoryRepository;
import it.workflowmanager.repository.ProductRepository;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository) {

        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id) {

        Category category = findCategory(id);

        return convertToDTO(category);
    }

    public CategoryResponseDTO createCategory(CategoryRequestDTO request) {

        validateUniqueName(request.name(), null);

        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());

        Category savedCategory = categoryRepository.save(category);

        return convertToDTO(savedCategory);
    }

    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO request) {

        Category category = findCategory(id);

        validateUniqueName(request.name(), id);

        category.setName(request.name());
        category.setDescription(request.description());

        Category updatedCategory = categoryRepository.save(category);

        return convertToDTO(updatedCategory);
    }

    public void deleteCategory(Long id) {

        Category category = findCategory(id);

        if (productRepository.existsByCategory_Id(id)) {
            throw new IllegalStateException(
                    "Impossibile eliminare la categoria: è associata a uno o più prodotti.");
        }

        categoryRepository.delete(category);
    }

    private Category findCategory(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria non trovata con ID: " + id));
    }

    private void validateUniqueName(String name, Long currentCategoryId) {

        boolean nameAlreadyExists;

        if (currentCategoryId == null) {
            nameAlreadyExists = categoryRepository.existsByNameIgnoreCase(name);
        } else {
            nameAlreadyExists = categoryRepository
                    .existsByNameIgnoreCaseAndIdNot(name, currentCategoryId);
        }

        if (nameAlreadyExists) {
            throw new IllegalArgumentException(
                    "Nome categoria già utilizzato da un'altra categoria.");
        }
    }

    private CategoryResponseDTO convertToDTO(Category category) {

        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}