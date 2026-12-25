package com.stockmaster.repository;

import com.stockmaster.model.Category;
import com.stockmaster.model.Product;
import com.stockmaster.model.Supplier;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des produits.
 */
public class ProductRepository extends BaseRepository<Product, Long> {

    public ProductRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Product.class);
    }

    public Optional<Product> findBySku(String sku) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where sku = :sku and deleted = false", Product.class)
                        .setParameter("sku", sku)
                        .uniqueResultOptional()
        );
    }

    public Optional<Product> findByBarcode(String barcode) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where barcode = :barcode and deleted = false", Product.class)
                        .setParameter("barcode", barcode)
                        .uniqueResultOptional()
        );
    }

    public List<Product> findByCategory(Category category) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where category = :category and deleted = false order by name", Product.class)
                        .setParameter("category", category)
                        .list()
        );
    }

    public List<Product> findBySupplier(Supplier supplier) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where supplier = :supplier and deleted = false order by name", Product.class)
                        .setParameter("supplier", supplier)
                        .list()
        );
    }

    public List<Product> findLowStockProducts() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where trackStock = true and quantityInStock - reservedQuantity <= alertThreshold and deleted = false order by quantityInStock", Product.class)
                        .list()
        );
    }

    public List<Product> findOutOfStockProducts() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where trackStock = true and quantityInStock - reservedQuantity <= 0 and deleted = false", Product.class)
                        .list()
        );
    }

    public List<Product> findActiveProducts() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where active = true and deleted = false order by name", Product.class)
                        .list()
        );
    }

    public List<Product> search(String query) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where (sku like :q or barcode like :q or name like :q or description like :q) and deleted = false order by name", Product.class)
                        .setParameter("q", "%" + query + "%")
                        .list()
        );
    }

    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Product where salePrice between :min and :max and deleted = false order by salePrice", Product.class)
                        .setParameter("min", minPrice)
                        .setParameter("max", maxPrice)
                        .list()
        );
    }

    public List<Product> findTopSelling(int limit) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select p from Product p join p.saleItems si where p.deleted = false group by p order by sum(si.quantity) desc", Product.class)
                        .setMaxResults(limit)
                        .list()
        );
    }

    public long countLowStock() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select count(*) from Product where trackStock = true and quantityInStock - reservedQuantity <= alertThreshold and deleted = false", Long.class)
                        .uniqueResult()
        );
    }

    public long countOutOfStock() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select count(*) from Product where trackStock = true and quantityInStock - reservedQuantity <= 0 and deleted = false", Long.class)
                        .uniqueResult()
        );
    }

    public BigDecimal getTotalStockValue() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select sum(p.purchasePrice * p.quantityInStock) from Product p where p.deleted = false", BigDecimal.class)
                        .uniqueResult()
        );
    }

    public void updateStock(Long productId, int quantityChange) {
        executeInTransaction(session -> {
            Product product = session.get(Product.class, productId);
            if (product != null) {
                product.setQuantityInStock(product.getQuantityInStock() + quantityChange);
                session.merge(product);
            }
        });
    }

    public void reserveStock(Long productId, int quantity) {
        executeInTransaction(session -> {
            Product product = session.get(Product.class, productId);
            if (product != null) {
                product.setReservedQuantity(product.getReservedQuantity() + quantity);
                session.merge(product);
            }
        });
    }

    public void releaseReservedStock(Long productId, int quantity) {
        executeInTransaction(session -> {
            Product product = session.get(Product.class, productId);
            if (product != null) {
                product.setReservedQuantity(Math.max(0, product.getReservedQuantity() - quantity));
                session.merge(product);
            }
        });
    }
}