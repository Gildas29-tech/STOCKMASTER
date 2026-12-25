package com.stockmaster.service;

import com.stockmaster.model.MovementType;
import com.stockmaster.model.Product;
import com.stockmaster.model.StockMovement;
import com.stockmaster.model.User;
import com.stockmaster.repository.ProductRepository;
import com.stockmaster.repository.StockMovementRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Service pour la gestion des mouvements de stock.
 */
public class StockMovementService {

    private final StockMovementRepository repository;
    private final ProductRepository productRepository;
    private final AuditLogService auditLogService;

    public StockMovementService(StockMovementRepository repository, AuditLogService auditLogService) {
        this(repository, null, auditLogService);
    }

    public StockMovementService(StockMovementRepository repository, ProductRepository productRepository,
                                AuditLogService auditLogService) {
        this.repository = repository;
        this.productRepository = productRepository;
        this.auditLogService = auditLogService;
    }

    public void recordMovement(Product product, MovementType type, int quantity,
                               int quantityBefore, int quantityAfter,
                               BigDecimal unitCost, String referenceType,
                               Long referenceId, String referenceNumber, User user) {

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setMovementType(type);
        movement.setQuantity(quantity);
        movement.setQuantityBefore(quantityBefore);
        movement.setQuantityAfter(quantityAfter);
        movement.setUnitCost(unitCost);
        movement.setTotalCost(unitCost != null ? unitCost.multiply(BigDecimal.valueOf(quantity)) : BigDecimal.ZERO);
        movement.setReferenceType(referenceType);
        movement.setReferenceId(referenceId);
        movement.setReferenceNumber(referenceNumber);
        movement.setUser(user);
        movement.setMovementDate(LocalDateTime.now());

        repository.recordMovement(movement);
    }

    public void recordAdjustment(Product product, int quantityChange, String reason, User user) {
        if (quantityChange == 0) {
            return;
        }

        MovementType type = quantityChange > 0 ? MovementType.ADJUSTMENT_IN : MovementType.ADJUSTMENT_OUT;
        int qty = Math.abs(quantityChange);
        int quantityAfter = product.getQuantityInStock();
        int quantityBefore = quantityAfter - quantityChange;

        recordMovement(product, type, qty,
                quantityBefore,
                quantityAfter,
                product.getPurchasePrice(),
                "ADJUSTMENT", null, reason, user);

        auditLogService.log(product, AuditLogService.getActionForUpdate(),
                "Ajustement stock : " + (quantityChange > 0 ? "+" : "") + quantityChange + " (" + reason + ")");
    }

    public void recordInitialStock(Product product, int quantity, User user) {
        validateQuantity(quantity);
        int quantityBefore = product.getQuantityInStock();

        product.setQuantityInStock(quantity);
        saveProduct(product);

        recordMovement(product, MovementType.INITIAL_STOCK, quantity,
                quantityBefore, quantity,
                product.getPurchasePrice(),
                "INITIAL", null, "Stock initial", user);

        auditLogService.log(product, AuditLogService.getActionForUpdate(),
                "Stock initial defini : " + quantity);
    }

    public void recordInventory(Product product, int countedQuantity, User user) {
        validateQuantity(countedQuantity);
        int difference = countedQuantity - product.getQuantityInStock();
        if (difference != 0) {
            MovementType type = difference > 0 ? MovementType.ADJUSTMENT_IN : MovementType.ADJUSTMENT_OUT;
            int quantityBefore = product.getQuantityInStock();

            product.setQuantityInStock(countedQuantity);
            saveProduct(product);

            recordMovement(product, type, Math.abs(difference),
                    quantityBefore,
                    countedQuantity,
                    product.getPurchasePrice(),
                    "INVENTORY", null, "Inventaire physique", user);

            auditLogService.log(product, AuditLogService.getActionForUpdate(),
                    "Inventaire physique : " + quantityBefore + " -> " + countedQuantity);
        }
    }

    public void recordLoss(Product product, int quantity, String reason, User user) {
        recordStockReduction(product, MovementType.LOSS, quantity, "LOSS", reason, user);
    }

    public void recordDamaged(Product product, int quantity, String reason, User user) {
        recordStockReduction(product, MovementType.DAMAGED, quantity, "DAMAGED", reason, user);
    }

    public void recordExpired(Product product, int quantity, String reason, User user) {
        recordStockReduction(product, MovementType.EXPIRED, quantity, "EXPIRED", reason, user);
    }

    private void recordStockReduction(Product product, MovementType type, int quantity,
                                      String referenceType, String reason, User user) {
        validateQuantity(quantity);
        int quantityBefore = product.getQuantityInStock();
        int quantityAfter = Math.max(0, quantityBefore - quantity);
        int actualQuantity = quantityBefore - quantityAfter;
        if (actualQuantity == 0) {
            return;
        }

        product.setQuantityInStock(quantityAfter);
        saveProduct(product);

        recordMovement(product, type, actualQuantity,
                quantityBefore,
                quantityAfter,
                product.getPurchasePrice(),
                referenceType, null, reason, user);

        auditLogService.log(product, AuditLogService.getActionForUpdate(),
                "Sortie stock (" + type + ") : " + quantityBefore + " -> " + quantityAfter
                        + " (" + reason + ")");
    }

    private void validateQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("La quantite ne peut pas etre negative");
        }
    }

    private void saveProduct(Product product) {
        if (productRepository != null) {
            productRepository.save(product);
        }
    }
}