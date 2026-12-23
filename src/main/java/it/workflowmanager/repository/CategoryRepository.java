
package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.workflowmanager.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

}
