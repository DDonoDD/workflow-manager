package it.workflowmanager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import it.workflowmanager.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmailIgnoreCase(String email);

    Optional<Customer> findByVatNumber(String vatNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByVatNumber(String vatNumber);
}