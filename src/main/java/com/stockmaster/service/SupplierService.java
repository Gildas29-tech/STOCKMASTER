package com.stockmaster.service;

import com.stockmaster.model.Supplier;
import com.stockmaster.repository.SupplierRepository;
import com.stockmaster.service.AuditLogService;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des fournisseurs.
 */
public class SupplierService extends BaseService<Supplier, Long, SupplierRepository> {

    private final AuditLogService auditLogService;

    public SupplierService(SupplierRepository supplierRepository, AuditLogService auditLogService) {
        super(supplierRepository);
        this.auditLogService = auditLogService;
    }

    public Supplier createSupplier(String name, String contactName, String phone, String email,
                                   String address, String city, String postalCode, String country,
                                   String taxId, String paymentTerms, String notes) {

        if (repository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Ce fournisseur existe déjà");
        }
        if (email != null && repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Cet email existe déjà");
        }

        Supplier supplier = new Supplier();
        supplier.setName(name);
        supplier.setContactName(contactName);
        supplier.setPhone(phone);
        supplier.setEmail(email);
        supplier.setAddress(address);
        supplier.setCity(city);
        supplier.setPostalCode(postalCode);
        supplier.setCountry(country);
        supplier.setTaxId(taxId);
        supplier.setPaymentTerms(paymentTerms);
        supplier.setNotes(notes);
        supplier.setActive(true);

        Supplier saved = save(supplier);
        auditLogService.log(saved, AuditLogService.getActionForCreate(), "Fournisseur créé");
        return saved;
    }

    public Supplier updateSupplier(Supplier supplier, String name, String contactName, String phone,
                                   String email, String address, String city, String postalCode,
                                   String country, String taxId, String paymentTerms, String notes,
                                   boolean active) {

        supplier.setName(name);
        supplier.setContactName(contactName);
        supplier.setPhone(phone);
        supplier.setEmail(email);
        supplier.setAddress(address);
        supplier.setCity(city);
        supplier.setPostalCode(postalCode);
        supplier.setCountry(country);
        supplier.setTaxId(taxId);
        supplier.setPaymentTerms(paymentTerms);
        supplier.setNotes(notes);
        supplier.setActive(active);

        Supplier saved = save(supplier);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Fournisseur modifié");
        return saved;
    }

    public List<Supplier> findActiveSuppliers() {
        return repository.findActiveSuppliers();
    }

    public List<Supplier> searchSuppliers(String query) {
        return repository.search(query);
    }

    public List<Supplier> findWithPendingOrders() {
        return repository.findWithPendingOrders();
    }

    public Optional<Supplier> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Override
    protected Class<Supplier> entityClass() {
        return Supplier.class;
    }
}