package com.stockmaster.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant une vente.
 */
@Getter
@Setter
@ToString(callSuper = true, exclude = {"customer", "salesUser", "items", "payments"})
@Entity
@Table(name = "sales")
public class Sale extends BaseEntity {

    @Column(name = "invoice_number", nullable = false, length = 50, unique = true)
    private String invoiceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User salesUser;

    @Column(name = "sale_date", nullable = false)
    private LocalDateTime saleDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SaleStatus status = SaleStatus.DRAFT;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "paid_amount", precision = 12, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "change_amount", precision = 12, scale = 2)
    private BigDecimal changeAmount = BigDecimal.ZERO;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "cancelled_reason", length = 500)
    private String cancelledReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by")
    private User cancelledBy;

    @OneToMany(mappedBy = "sale", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SaleItem> items = new HashSet<>();

    @OneToMany(mappedBy = "sale", fetch = FetchType.LAZY)
    private Set<Payment> payments = new HashSet<>();

    public BigDecimal getBalanceDue() {
        return totalAmount.subtract(paidAmount);
    }

    public boolean isFullyPaid() {
        return getBalanceDue().compareTo(BigDecimal.ZERO) <= 0;
    }

    public void addItem(SaleItem item) {
        items.add(item);
        item.setSale(this);
        recalculateTotals();
    }

    public void removeItem(SaleItem item) {
        items.remove(item);
        item.setSale(null);
        recalculateTotals();
    }

    private void recalculateTotals() {
        this.subtotal = items.stream()
                .map(SaleItem::getLineSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.taxAmount = items.stream()
                .map(SaleItem::getLineTax)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.discountAmount = items.stream()
                .map(SaleItem::getLineDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = subtotal.add(taxAmount).subtract(discountAmount);
    }

    public void markAsCompleted() {
        this.status = SaleStatus.COMPLETED;
    }

    public void markAsCancelled(String reason, User cancelledBy) {
        this.status = SaleStatus.CANCELLED;
        this.cancelledReason = reason;
        this.cancelledAt = LocalDateTime.now();
        this.cancelledBy = cancelledBy;
    }
}