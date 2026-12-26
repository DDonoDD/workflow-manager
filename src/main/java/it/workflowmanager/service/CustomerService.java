package it.workflowmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.workflowmanager.dto.CustomerRequestDTO;
import it.workflowmanager.dto.CustomerResponseDTO;
import it.workflowmanager.entity.Customer;
import it.workflowmanager.exception.ResourceNotFoundException;
import it.workflowmanager.repository.CustomerRepository;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {
        return convertToDTO(findCustomer(id));
    }

    public CustomerResponseDTO createCustomer(CustomerRequestDTO request) {

        validateCustomer(request);
        validateDuplicates(request, null);

        Customer customer = new Customer();

        updateCustomerFields(customer, request);

        return convertToDTO(customerRepository.save(customer));
    }

    public CustomerResponseDTO updateCustomer(
            Long id,
            CustomerRequestDTO request) {

        Customer customer = findCustomer(id);

        validateCustomer(request);
        validateDuplicates(request, id);

        updateCustomerFields(customer, request);

        return convertToDTO(customerRepository.save(customer));
    }

    public void deleteCustomer(Long id) {
        Customer customer = findCustomer(id);
        customerRepository.delete(customer);
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente non trovato con ID: " + id));
    }

    private void validateCustomer(CustomerRequestDTO request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "I dati del cliente sono obbligatori.");
        }

        boolean hasCompanyName = request.companyName() != null
                && !request.companyName().isBlank();

        boolean hasFirstName = request.firstName() != null
                && !request.firstName().isBlank();

        boolean hasLastName = request.lastName() != null
                && !request.lastName().isBlank();

        if (!hasCompanyName && (!hasFirstName || !hasLastName)) {
            throw new IllegalArgumentException(
                    "Inserire nome e cognome per un privato oppure la ragione sociale per un'azienda.");
        }
    }

    private void validateDuplicates(
            CustomerRequestDTO request,
            Long currentCustomerId) {

        if (request.email() != null && !request.email().isBlank()) {

            customerRepository.findByEmailIgnoreCase(request.email())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(currentCustomerId)) {
                            throw new IllegalArgumentException(
                                    "Email già utilizzata da un altro cliente.");
                        }
                    });
        }

        if (request.vatNumber() != null
                && !request.vatNumber().isBlank()) {

            customerRepository.findByVatNumber(request.vatNumber())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(currentCustomerId)) {
                            throw new IllegalArgumentException(
                                    "Partita IVA già utilizzata da un altro cliente.");
                        }
                    });
        }
    }

    private void updateCustomerFields(
            Customer customer,
            CustomerRequestDTO request) {

        customer.setFirstName(normalize(request.firstName()));
        customer.setLastName(normalize(request.lastName()));
        customer.setCompanyName(normalize(request.companyName()));
        customer.setEmail(normalize(request.email()));
        customer.setPhone(normalize(request.phone()));
        customer.setVatNumber(normalize(request.vatNumber()));
        customer.setAddress(normalize(request.address()));
        customer.setCity(normalize(request.city()));
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private CustomerResponseDTO convertToDTO(Customer customer) {

        return new CustomerResponseDTO(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getCompanyName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getVatNumber(),
                customer.getAddress(),
                customer.getCity()
        );
    }
}