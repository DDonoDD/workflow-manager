
package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.workflowmanager.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

}
