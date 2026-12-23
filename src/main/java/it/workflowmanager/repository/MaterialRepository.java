package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import it.workflowmanager.entity.Material;

public interface MaterialRepository extends JpaRepository<Material, Long> {

}