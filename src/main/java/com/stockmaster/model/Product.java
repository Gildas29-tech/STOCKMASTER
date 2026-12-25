package com.stockmaster.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant un produit.
 */
@Getter
@Setter
@ToString(callSuper = true, exclude = {"category", "supplier", "purchaseItems", "saleItems", "stockMovements"})
@Entity
@Table(name = "products", uniqueConstraints = {
        @UniqueConstraint(name = "uk_products_sku", columnNames = "sku"),
        @UniqueConstraint(name = "uk_products_barcode", columnNames = "barcode")
})
public class Product extends BaseEntity {

    @Column(name = "sku", nullable = false, length = 50)
    private String sku;

    @Column(name = "barcode", length = 50)
    private String barcode;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "purchase_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal purchasePrice = BigDecimal.ZERO;

    @Column(name = "sale_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal salePrice = BigDecimal.ZERO;

    @Column(name = "wholesale_price", precision = 10, scale = 2)
    private BigDecimal wholesalePrice;

    @Column(name = "quantity_in_stock", nullable = false)
    private int quantityInStock = 0;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity = 0;

    @Column(name = "alert_threshold", nullable = false)
    private int alertThreshold = 10;

    @Column(name = "max_stock_level")
    private Integer maxStockLevel;

    @Column(name = "unit", length = 20)
    private String unit = "PCS";

    @Column(name = "weight", precision = 8, scale = 3)
    private BigDecimal weight;

    @Column(name = "dimensions", length = 100)
    private String dimensions;

    @Column(name = "image_path", length = 500)
    private String imagePath;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "track_stock", nullable = false)
    private boolean trackStock = true;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private Set<PurchaseItem> purchaseItems = new HashSet<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private Set<SaleItem> saleItems = new HashSet<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private Set<StockMovement> stockMovements = new HashSet<>();

    public int getAvailableQuantity() {
        return quantityInStock - reservedQuantity;
    }

    public boolean isLowStock() {
        return trackStock && getAvailableQuantity() <= alertThreshold;
    }

    public boolean isOutOfStock() {
        return trackStock && getAvailableQuantity() <= 0;
    }

    public BigDecimal getStockValue() {
        return purchasePrice.multiply(BigDecimal.valueOf(quantityInStock));
    }

    public BigDecimal getPotentialRevenue() {
        return salePrice.multiply(BigDecimal.valueOf(getAvailableQuantity()));
    }
}