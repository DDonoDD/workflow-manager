package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.ProductRequestDTO;
import it.workflowmanager.dto.ProductResponseDTO;
import it.workflowmanager.entity.Category;
import it.workflowmanager.entity.Product;
import it.workflowmanager.exception.ResourceNotFoundException;
import it.workflowmanager.repository.CategoryRepository;
import it.workflowmanager.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = findProduct(id);
        return convertToDTO(product);
    }

    public ProductResponseDTO createProduct(ProductRequestDTO request) {

        validateUniqueSku(request.sku(), null);

        Category category = findCategory(request.categoryId());

        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(request.active());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);

        return convertToDTO(savedProduct);
    }

    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {

        Product product = findProduct(id);

        validateUniqueSku(request.sku(), id);

        Category category = findCategory(request.categoryId());

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(request.active());
        product.setCategory(category);

        Product updatedProduct = productRepository.save(product);

        return convertToDTO(updatedProduct);
    }

    public void deleteProduct(Long id) {
        Product product = findProduct(id);
        productRepository.delete(product);
    }

    private void validateUniqueSku(String sku, Long currentProductId) {

        boolean skuAlreadyExists;

        if (currentProductId == null) {
            skuAlreadyExists = productRepository.existsBySkuIgnoreCase(sku);
        } else {
            skuAlreadyExists = productRepository.existsBySkuIgnoreCaseAndIdNot(
                    sku, currentProductId);
        }

        if (skuAlreadyExists) {
            throw new IllegalArgumentException(
                    "SKU già utilizzato da un altro prodotto.");
        }
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prodotto non trovato con ID: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria non trovata con ID: " + id));
    }

    private ProductResponseDTO convertToDTO(Product product) {

        Category category = product.getCategory();

        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.isActive(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null,
                category != null ? category.getDescription() : null
        );
    }
}