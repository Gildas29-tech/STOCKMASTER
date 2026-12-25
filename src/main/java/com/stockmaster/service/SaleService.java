package com.stockmaster.service;

import com.stockmaster.model.*;
import com.stockmaster.repository.SaleRepository;
import com.stockmaster.repository.ProductRepository;
import com.stockmaster.repository.CustomerRepository;
import com.stockmaster.service.AuditLogService;
import com.stockmaster.service.StockMovementService;
import com.stockmaster.service.PaymentService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des ventes.
 */
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final StockMovementService stockMovementService;
    private final PaymentService paymentService;
    private final AuditLogService auditLogService;

    public SaleService(SaleRepository saleRepository,
                       ProductRepository productRepository,
                       CustomerRepository customerRepository,
                       StockMovementService stockMovementService,
                       PaymentService paymentService,
                       AuditLogService auditLogService) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.stockMovementService = stockMovementService;
        this.paymentService = paymentService;
        this.auditLogService = auditLogService;
    }

    public Sale createSale(User user, Customer customer) {
        Sale sale = new Sale();
        sale.setInvoiceNumber(saleRepository.generateNextInvoiceNumber());
        sale.setSalesUser(user);
        sale.setCustomer(customer);
        sale.setSaleDate(LocalDateTime.now());
        sale.setStatus(SaleStatus.DRAFT);

        Sale saved = saleRepository.save(sale);
        auditLogService.log(saved, AuditLogService.getActionForCreate(), "Vente créée : " + saved.getInvoiceNumber());
        return saved;
    }

    public Sale addItem(Sale sale, Product product, int quantity,
                        BigDecimal unitPrice, BigDecimal discountPercent,
                        BigDecimal taxPercent) {

        if (sale.getStatus() != SaleStatus.DRAFT) {
            throw new IllegalStateException("Impossible de modifier une vente non brouillon");
        }

        if (product.isTrackStock() && product.getAvailableQuantity() < quantity) {
            throw new IllegalStateException("Stock insuffisant pour " + product.getName() +
                    " (disponible: " + product.getAvailableQuantity() + ")");
        }

        SaleItem item = new SaleItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setDiscountPercent(discountPercent != null ? discountPercent : BigDecimal.ZERO);
        item.setTaxPercent(taxPercent != null ? taxPercent : BigDecimal.ZERO);

        sale.addItem(item);

        if (product.isTrackStock()) {
            productRepository.reserveStock(product.getId(), quantity);
        }

        Sale saved = saleRepository.save(sale);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Article ajouté à la vente");
        return saved;
    }

    public Sale removeItem(Sale sale, SaleItem item) {
        if (sale.getStatus() != SaleStatus.DRAFT) {
            throw new IllegalStateException("Impossible de modifier une vente non brouillon");
        }

        if (item.getProduct().isTrackStock()) {
            productRepository.releaseReservedStock(item.getProduct().getId(), item.getQuantity());
        }

        sale.removeItem(item);
        Sale saved = saleRepository.save(sale);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Article retiré de la vente");
        return saved;
    }

    public Sale completeSale(Sale sale, User user) {
        if (sale.getStatus() != SaleStatus.DRAFT && sale.getStatus() != SaleStatus.PENDING) {
            throw new IllegalStateException("Seules les ventes en brouillon ou en attente peuvent être finalisées");
        }
        if (sale.getItems().isEmpty()) {
            throw new IllegalStateException("Impossible de finaliser une vente vide");
        }

        // Décrémenter le stock
        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            if (product.isTrackStock()) {
                int oldQty = product.getQuantityInStock();
                int newQty = oldQty - item.getQuantity();
                product.setQuantityInStock(newQty);
                product.setReservedQuantity(product.getReservedQuantity() - item.getQuantity());
                productRepository.save(product);

                stockMovementService.recordMovement(
                        product, MovementType.SALE, item.getQuantity(),
                        oldQty, newQty,
                        product.getPurchasePrice(),
                        "SALE", sale.getId(), sale.getInvoiceNumber(), user
                );
            }
        }

        sale.setStatus(SaleStatus.COMPLETED);
        Sale saved = saleRepository.save(sale);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Vente finalisée : " + saved.getInvoiceNumber());
        return saved;
    }

    public Sale addPayment(Sale sale, PaymentMethod method, BigDecimal amount, User user) {
        if (sale.getStatus() != SaleStatus.COMPLETED && sale.getStatus() != SaleStatus.PENDING) {
            throw new IllegalStateException("Impossible d'ajouter un paiement à cette vente");
        }

        BigDecimal balanceDue = sale.getBalanceDue();
        if (amount.compareTo(balanceDue) > 0) {
            throw new IllegalArgumentException("Le montant dépasse le solde dû (" + balanceDue + ")");
        }

        Payment payment = paymentService.createPayment(sale, method, amount, user);
        sale.setPaidAmount(sale.getPaidAmount().add(amount));

        if (sale.getPaidAmount().compareTo(sale.getTotalAmount()) >= 0) {
            sale.setStatus(SaleStatus.COMPLETED);
        }

        Sale saved = saleRepository.save(sale);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(),
                "Paiement ajouté : " + method.getLabel() + " - " + amount);
        return saved;
    }

    public Sale cancelSale(Sale sale, String reason, User user) {
        if (sale.getStatus() == SaleStatus.CANCELLED || sale.getStatus() == SaleStatus.REFUNDED) {
            throw new IllegalStateException("Cette vente est déjà annulée ou remboursée");
        }

        // Remettre le stock si la vente était finalisée
        if (sale.getStatus() == SaleStatus.COMPLETED) {
            for (SaleItem item : sale.getItems()) {
                Product product = item.getProduct();
                if (product.isTrackStock()) {
                    int oldQty = product.getQuantityInStock();
                    int newQty = oldQty + item.getQuantity();
                    product.setQuantityInStock(newQty);
                    productRepository.save(product);

                    stockMovementService.recordMovement(
                            product, MovementType.SALE_RETURN, item.getQuantity(),
                            oldQty, newQty,
                            product.getPurchasePrice(),
                            "SALE_RETURN", sale.getId(), sale.getInvoiceNumber(), user
                    );
                }
            }
        } else if (sale.getStatus() == SaleStatus.DRAFT || sale.getStatus() == SaleStatus.PENDING) {
            // Libérer le stock réservé
            for (SaleItem item : sale.getItems()) {
                if (item.getProduct().isTrackStock()) {
                    productRepository.releaseReservedStock(item.getProduct().getId(), item.getQuantity());
                }
            }
        }

        sale.markAsCancelled(reason, user);
        Sale saved = saleRepository.save(sale);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Vente annulée : " + reason);
        return saved;
    }

    public Sale refundSale(Sale sale, BigDecimal amount, String reason, User user) {
        if (sale.getStatus() != SaleStatus.COMPLETED) {
            throw new IllegalStateException("Seules les ventes finalisées peuvent être remboursées");
        }
        if (amount.compareTo(sale.getPaidAmount()) > 0) {
            throw new IllegalArgumentException("Le montant du remboursement dépasse le montant payé");
        }

        // Créer un paiement de remboursement (négatif)
        Payment refund = paymentService.createRefund(sale, amount, reason, user);
        sale.setPaidAmount(sale.getPaidAmount().subtract(amount));

        if (sale.getPaidAmount().compareTo(BigDecimal.ZERO) <= 0) {
            sale.setStatus(SaleStatus.REFUNDED);
        } else {
            sale.setStatus(SaleStatus.PARTIAL_REFUND);
        }

        Sale saved = saleRepository.save(sale);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Remboursement : " + amount + " - " + reason);
        return saved;
    }

    public List<Sale> findByCustomer(Customer customer) {
        return saleRepository.findByCustomer(customer);
    }

    public List<Sale> findByUser(User user) {
        return saleRepository.findByUser(user);
    }

    public List<Sale> findByStatus(SaleStatus status) {
        return saleRepository.findByStatus(status);
    }

    public List<Sale> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleRepository.findByDateRange(startDate, endDate);
    }

    public List<Sale> findTodaysSales() {
        return saleRepository.findTodaysSales();
    }

    public List<Sale> findUnpaidSales() {
        return saleRepository.findUnpaidSales();
    }

    public BigDecimal getTotalSalesAmount(LocalDate startDate, LocalDate endDate) {
        return saleRepository.getTotalSalesAmount(startDate, endDate);
    }

    public BigDecimal getTotalPaidAmount(LocalDate startDate, LocalDate endDate) {
        return saleRepository.getTotalPaidAmount(startDate, endDate);
    }

    public long countTodaysSales() {
        return saleRepository.countTodaysSales();
    }

    public List<Object[]> getDailySalesReport(LocalDate startDate, LocalDate endDate) {
        return saleRepository.getDailySalesReport(startDate, endDate);
    }

    public List<Object[]> getSalesByUserReport(LocalDate startDate, LocalDate endDate) {
        return saleRepository.getSalesByUserReport(startDate, endDate);
    }

    public Optional<Sale> findByInvoiceNumber(String invoiceNumber) {
        return saleRepository.findByInvoiceNumber(invoiceNumber);
    }
}