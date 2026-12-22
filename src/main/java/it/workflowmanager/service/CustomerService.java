
package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import it.workflowmanager.entity.Customer;
import it.workflowmanager.repository.CustomerRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
    return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Cliente non trovato con ID: " + id));
}

    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, Customer customerData) {
        Customer customer = getCustomerById(id);

        customer.setFirstName(customerData.getFirstName());
        customer.setLastName(customerData.getLastName());
        customer.setCompanyName(customerData.getCompanyName());
        customer.setEmail(customerData.getEmail());
        customer.setPhone(customerData.getPhone());
        customer.setVatNumber(customerData.getVatNumber());
        customer.setAddress(customerData.getAddress());
        customer.setCity(customerData.getCity());

        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }
}
