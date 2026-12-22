
package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import it.workflowmanager.entity.Product;
import it.workflowmanager.repository.ProductRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Prodotto non trovato con ID: " + id));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productData) {
        Product product = getProductById(id);

        product.setName(productData.getName());
        product.setDescription(productData.getDescription());
        product.setSku(productData.getSku());
        product.setPrice(productData.getPrice());
        product.setStockQuantity(productData.getStockQuantity());
        product.setActive(productData.isActive());

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }
}
