
package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import it.workflowmanager.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

}
