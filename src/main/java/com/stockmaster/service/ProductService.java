package com.stockmaster.service;

import com.stockmaster.model.Category;
import com.stockmaster.model.Product;
import com.stockmaster.model.Supplier;
import com.stockmaster.model.User;
import com.stockmaster.model.MovementType;
import com.stockmaster.repository.ProductRepository;
import com.stockmaster.repository.CategoryRepository;
import com.stockmaster.repository.SupplierRepository;
import com.stockmaster.service.AuditLogService;
import com.stockmaster.service.StockMovementService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des produits.
 */
public class ProductService extends BaseService<Product, Long, ProductRepository> {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final AuditLogService auditLogService;
    private final StockMovementService stockMovementService;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository,
                          AuditLogService auditLogService,
                          StockMovementService stockMovementService) {
        super(productRepository);
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.auditLogService = auditLogService;
        this.stockMovementService = stockMovementService;
    }

    public Product createProduct(String sku, String barcode, String name, String description,
                                 Category category, Supplier supplier,
                                 BigDecimal purchasePrice, BigDecimal salePrice,
                                 BigDecimal wholesalePrice, int alertThreshold,
                                 String unit, boolean trackStock) {

        if (repository.findBySku(sku).isPresent()) {
            throw new IllegalArgumentException("Ce SKU existe déjà");
        }
        if (barcode != null && repository.findByBarcode(barcode).isPresent()) {
            throw new IllegalArgumentException("Ce code-barres existe déjà");
        }

        Product product = new Product();
        product.setSku(sku);
        product.setBarcode(barcode);
        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setPurchasePrice(purchasePrice);
        product.setSalePrice(salePrice);
        product.setWholesalePrice(wholesalePrice);
        product.setAlertThreshold(alertThreshold);
        product.setUnit(unit);
        product.setTrackStock(trackStock);
        product.setActive(true);

        Product saved = save(product);
        auditLogService.log(saved, AuditLogService.getActionForCreate(), "Produit créé");
        return saved;
    }

    public Product updateProduct(Product product, String name, String description,
                                 Category category, Supplier supplier,
                                 BigDecimal purchasePrice, BigDecimal salePrice,
                                 BigDecimal wholesalePrice, int alertThreshold,
                                 String unit, boolean trackStock, boolean active) {

        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setPurchasePrice(purchasePrice);
        product.setSalePrice(salePrice);
        product.setWholesalePrice(wholesalePrice);
        product.setAlertThreshold(alertThreshold);
        product.setUnit(unit);
        product.setTrackStock(trackStock);
        product.setActive(active);

        Product saved = save(product);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Produit modifié");
        return saved;
    }

    public void updateStock(Product product, int newQuantity, String reason, User user) {
        int oldQuantity = product.getQuantityInStock();
        if (oldQuantity == newQuantity) return;

        product.setQuantityInStock(newQuantity);
        save(product);

        stockMovementService.recordAdjustment(product, newQuantity - oldQuantity, reason, user);
        auditLogService.log(product, AuditLogService.getActionForUpdate(),
                "Stock mis à jour : " + oldQuantity + " → " + newQuantity);
    }

    public void addStock(Product product, int quantity, String referenceType, Long referenceId, String referenceNumber, User user) {
        int oldQuantity = product.getQuantityInStock();
        product.setQuantityInStock(oldQuantity + quantity);
        save(product);

        stockMovementService.recordMovement(product, MovementType.PURCHASE, quantity, oldQuantity, product.getQuantityInStock(),
                product.getPurchasePrice(), referenceType, referenceId, referenceNumber, user);
    }

    public void removeStock(Product product, int quantity, String referenceType, Long referenceId, String referenceNumber, User user) {
        int oldQuantity = product.getQuantityInStock();
        int newQuantity = Math.max(0, oldQuantity - quantity);
        product.setQuantityInStock(newQuantity);
        save(product);

        stockMovementService.recordMovement(product, MovementType.SALE, quantity, oldQuantity, newQuantity,
                product.getPurchasePrice(), referenceType, referenceId, referenceNumber, user);
    }

    public void reserveStock(Product product, int quantity) {
        repository.reserveStock(product.getId(), quantity);
    }

    public void releaseReservedStock(Product product, int quantity) {
        repository.releaseReservedStock(product.getId(), quantity);
    }

    public List<Product> findLowStockProducts() {
        return repository.findLowStockProducts();
    }

    public List<Product> findOutOfStockProducts() {
        return repository.findOutOfStockProducts();
    }

    public List<Product> findActiveProducts() {
        return repository.findActiveProducts();
    }

    public List<Product> findByCategory(Category category) {
        return repository.findByCategory(category);
    }

    public List<Product> findBySupplier(Supplier supplier) {
        return repository.findBySupplier(supplier);
    }

    public List<Product> searchProducts(String query) {
        return repository.search(query);
    }

    public List<Product> findTopSelling(int limit) {
        return repository.findTopSelling(limit);
    }

    public long countLowStock() {
        return repository.countLowStock();
    }

    public long countOutOfStock() {
        return repository.countOutOfStock();
    }

    public BigDecimal getTotalStockValue() {
        return repository.getTotalStockValue();
    }

    public Optional<Product> findBySku(String sku) {
        return repository.findBySku(sku);
    }

    public Optional<Product> findByBarcode(String barcode) {
        return repository.findByBarcode(barcode);
    }

    @Override
    protected Class<Product> entityClass() {
        return Product.class;
    }
}