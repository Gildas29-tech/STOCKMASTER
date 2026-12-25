package com.stockmaster.service;

import com.stockmaster.model.*;
import com.stockmaster.repository.PurchaseRepository;
import com.stockmaster.repository.ProductRepository;
import com.stockmaster.repository.SupplierRepository;
import com.stockmaster.service.AuditLogService;
import com.stockmaster.service.StockMovementService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des approvisionnements.
 */
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final StockMovementService stockMovementService;
    private final AuditLogService auditLogService;

    public PurchaseService(PurchaseRepository purchaseRepository,
                           ProductRepository productRepository,
                           SupplierRepository supplierRepository,
                           StockMovementService stockMovementService,
                           AuditLogService auditLogService) {
        this.purchaseRepository = purchaseRepository;
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.stockMovementService = stockMovementService;
        this.auditLogService = auditLogService;
    }

    public Purchase createPurchase(Supplier supplier, User user, LocalDate purchaseDate,
                                   LocalDate expectedDeliveryDate, String notes) {
        Purchase purchase = new Purchase();
        purchase.setReference(purchaseRepository.generateNextReference());
        purchase.setSupplier(supplier);
        purchase.setPurchaseUser(user);
        purchase.setPurchaseDate(purchaseDate);
        purchase.setExpectedDeliveryDate(expectedDeliveryDate);
        purchase.setNotes(notes);
        purchase.setStatus(PurchaseStatus.DRAFT);

        Purchase saved = purchaseRepository.save(purchase);
        auditLogService.log(saved, AuditLogService.getActionForCreate(), "Approvisionnement créé : " + saved.getReference());
        return saved;
    }

    public Purchase addItem(Purchase purchase, Product product, int quantityOrdered,
                            BigDecimal unitPrice, BigDecimal discountPercent,
                            BigDecimal taxPercent) {
        if (purchase.getStatus() != PurchaseStatus.DRAFT) {
            throw new IllegalStateException("Impossible de modifier un approvisionnement non brouillon");
        }

        PurchaseItem item = new PurchaseItem();
        item.setProduct(product);
        item.setQuantityOrdered(quantityOrdered);
        item.setUnitPrice(unitPrice);
        item.setDiscountPercent(discountPercent != null ? discountPercent : BigDecimal.ZERO);
        item.setTaxPercent(taxPercent != null ? taxPercent : BigDecimal.ZERO);

        purchase.addItem(item);
        Purchase saved = purchaseRepository.save(purchase);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Article ajouté à l'approvisionnement");
        return saved;
    }

    public Purchase removeItem(Purchase purchase, PurchaseItem item) {
        if (purchase.getStatus() != PurchaseStatus.DRAFT) {
            throw new IllegalStateException("Impossible de modifier un approvisionnement non brouillon");
        }

        purchase.removeItem(item);
        Purchase saved = purchaseRepository.save(purchase);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Article retiré de l'approvisionnement");
        return saved;
    }

    public Purchase confirmOrder(Purchase purchase, User user) {
        if (purchase.getStatus() != PurchaseStatus.DRAFT) {
            throw new IllegalStateException("Seuls les brouillons peuvent être commandés");
        }
        if (purchase.getItems().isEmpty()) {
            throw new IllegalStateException("Impossible de commander un approvisionnement vide");
        }

        purchase.setStatus(PurchaseStatus.ORDERED);
        Purchase saved = purchaseRepository.save(purchase);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Approvisionnement commandé");
        return saved;
    }

    public Purchase receiveItems(Purchase purchase, User user, LocalDate actualDeliveryDate) {
        if (purchase.getStatus() != PurchaseStatus.ORDERED && purchase.getStatus() != PurchaseStatus.PARTIAL) {
            throw new IllegalStateException("Seuls les approvisionnements commandés peuvent être reçus");
        }

        boolean allReceived = true;
        for (PurchaseItem item : purchase.getItems()) {
            if (item.getQuantityReceived() < item.getQuantityOrdered()) {
                int received = item.getQuantityOrdered() - item.getQuantityReceived();
                item.setQuantityReceived(item.getQuantityOrdered());

                Product product = item.getProduct();
                product.setQuantityInStock(product.getQuantityInStock() + received);
                productRepository.save(product);

                stockMovementService.recordMovement(
                        product, MovementType.PURCHASE, received,
                        product.getQuantityInStock() - received, product.getQuantityInStock(),
                        item.getUnitPrice(),
                        "PURCHASE", purchase.getId(), purchase.getReference(), user
                );
            }
            if (item.getQuantityReceived() < item.getQuantityOrdered()) {
                allReceived = false;
            }
        }

        purchase.setActualDeliveryDate(actualDeliveryDate);
        purchase.setStatus(allReceived ? PurchaseStatus.RECEIVED : PurchaseStatus.PARTIAL);

        Purchase saved = purchaseRepository.save(purchase);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Marchandises reçues : " + saved.getReference());
        return saved;
    }

    public Purchase receivePartial(Purchase purchase, User user, Long itemId, int quantityReceived) {
        if (purchase.getStatus() != PurchaseStatus.ORDERED && purchase.getStatus() != PurchaseStatus.PARTIAL) {
            throw new IllegalStateException("Seuls les approvisionnements commandés peuvent être reçus partiellement");
        }

        PurchaseItem item = purchase.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Article non trouvé"));

        int pending = item.getQuantityOrdered() - item.getQuantityReceived();
        if (quantityReceived > pending) {
            throw new IllegalArgumentException("Quantité reçue supérieure au reste à recevoir");
        }

        item.setQuantityReceived(item.getQuantityReceived() + quantityReceived);

        Product product = item.getProduct();
        product.setQuantityInStock(product.getQuantityInStock() + quantityReceived);
        productRepository.save(product);

        stockMovementService.recordMovement(
                product, MovementType.PURCHASE, quantityReceived,
                product.getQuantityInStock() - quantityReceived, product.getQuantityInStock(),
                item.getUnitPrice(),
                "PURCHASE", purchase.getId(), purchase.getReference(), user
        );

        boolean allReceived = purchase.getItems().stream()
                .allMatch(i -> i.getQuantityReceived() >= i.getQuantityOrdered());

        purchase.setStatus(allReceived ? PurchaseStatus.RECEIVED : PurchaseStatus.PARTIAL);
        if (allReceived) {
            purchase.setActualDeliveryDate(LocalDate.now());
        }

        Purchase saved = purchaseRepository.save(purchase);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Réception partielle : " + saved.getReference());
        return saved;
    }

    public Purchase cancelPurchase(Purchase purchase, String reason, User user) {
        if (purchase.getStatus() == PurchaseStatus.RECEIVED || purchase.getStatus() == PurchaseStatus.RETURNED) {
            throw new IllegalStateException("Impossible d'annuler un approvisionnement déjà reçu ou retourné");
        }

        // Si partiellement reçu, il faut remettre le stock
        if (purchase.getStatus() == PurchaseStatus.PARTIAL) {
            for (PurchaseItem item : purchase.getItems()) {
                if (item.getQuantityReceived() > 0) {
                    Product product = item.getProduct();
                    product.setQuantityInStock(product.getQuantityInStock() - item.getQuantityReceived());
                    productRepository.save(product);

                    stockMovementService.recordMovement(
                            product, MovementType.PURCHASE_RETURN, item.getQuantityReceived(),
                            product.getQuantityInStock() + item.getQuantityReceived(), product.getQuantityInStock(),
                            item.getUnitPrice(),
                            "PURCHASE_RETURN", purchase.getId(), purchase.getReference(), user
                    );
                }
            }
        }

        purchase.setStatus(PurchaseStatus.CANCELLED);
        purchase.setNotes(purchase.getNotes() + "\nAnnulé : " + reason);

        Purchase saved = purchaseRepository.save(purchase);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Approvisionnement annulé : " + reason);
        return saved;
    }

    public List<Purchase> findBySupplier(Supplier supplier) {
        return purchaseRepository.findBySupplier(supplier);
    }

    public List<Purchase> findByStatus(PurchaseStatus status) {
        return purchaseRepository.findByStatus(status);
    }

    public List<Purchase> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return purchaseRepository.findByDateRange(startDate, endDate);
    }

    public List<Purchase> findPendingReceipts() {
        return purchaseRepository.findPendingReceipts();
    }

    public List<Purchase> findOverdueReceipts() {
        return purchaseRepository.findOverdueReceipts();
    }

    public BigDecimal getTotalPurchasesAmount(LocalDate startDate, LocalDate endDate) {
        return purchaseRepository.getTotalPurchasesAmount(startDate, endDate);
    }
}