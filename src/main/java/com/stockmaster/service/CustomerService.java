package com.stockmaster.service;

import com.stockmaster.model.Customer;
import com.stockmaster.repository.CustomerRepository;
import com.stockmaster.service.AuditLogService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des clients.
 */
public class CustomerService extends BaseService<Customer, Long, CustomerRepository> {

    private final AuditLogService auditLogService;

    public CustomerService(CustomerRepository customerRepository, AuditLogService auditLogService) {
        super(customerRepository);
        this.auditLogService = auditLogService;
    }

    public Customer createCustomer(String code, String firstName, String lastName,
                                   String email, String phone, String address,
                                   String city, String postalCode, String country,
                                   String taxId, BigDecimal creditLimit, String notes) {

        if (repository.findByCode(code).isPresent()) {
            throw new IllegalArgumentException("Ce code client existe déjà");
        }
        if (email != null && repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Cet email existe déjà");
        }
        if (phone != null && repository.findByPhone(phone).isPresent()) {
            throw new IllegalArgumentException("Ce téléphone existe déjà");
        }

        Customer customer = new Customer();
        customer.setCode(code);
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setAddress(address);
        customer.setCity(city);
        customer.setPostalCode(postalCode);
        customer.setCountry(country);
        customer.setTaxId(taxId);
        customer.setCreditLimit(creditLimit);
        customer.setNotes(notes);
        customer.setActive(true);

        Customer saved = save(customer);
        auditLogService.log(saved, AuditLogService.getActionForCreate(), "Client créé");
        return saved;
    }

    public Customer updateCustomer(Customer customer, String firstName, String lastName,
                                   String email, String phone, String address,
                                   String city, String postalCode, String country,
                                   String taxId, BigDecimal creditLimit, String notes,
                                   boolean active) {

        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setAddress(address);
        customer.setCity(city);
        customer.setPostalCode(postalCode);
        customer.setCountry(country);
        customer.setTaxId(taxId);
        customer.setCreditLimit(creditLimit);
        customer.setNotes(notes);
        customer.setActive(active);

        Customer saved = save(customer);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Client modifié");
        return saved;
    }

    public void updateBalance(Customer customer, BigDecimal amount) {
        BigDecimal oldBalance = customer.getCurrentBalance();
        customer.setCurrentBalance(oldBalance.add(amount));
        save(customer);
        auditLogService.log(customer, AuditLogService.getActionForUpdate(),
                "Solde mis à jour : " + oldBalance + " → " + customer.getCurrentBalance());
    }

    public List<Customer> findActiveCustomers() {
        return repository.findActiveCustomers();
    }

    public List<Customer> searchCustomers(String query) {
        return repository.search(query);
    }

    public List<Customer> findWithCreditBalance() {
        return repository.findWithCreditBalance();
    }

    public List<Customer> findTopCustomers(int limit) {
        return repository.findTopCustomers(limit);
    }

    public Optional<Customer> findByCode(String code) {
        return repository.findByCode(code);
    }

    public Optional<Customer> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    public Optional<Customer> findByPhone(String phone) {
        return repository.findByPhone(phone);
    }

    @Override
    protected Class<Customer> entityClass() {
        return Customer.class;
    }
}