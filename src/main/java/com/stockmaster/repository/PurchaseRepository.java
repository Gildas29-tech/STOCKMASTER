package com.stockmaster.repository;

import com.stockmaster.model.Purchase;
import com.stockmaster.model.PurchaseStatus;
import com.stockmaster.model.Supplier;
import com.stockmaster.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des approvisionnements.
 */
public class PurchaseRepository extends BaseRepository<Purchase, Long> {

    public PurchaseRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Purchase.class);
    }

    public Optional<Purchase> findByReference(String reference) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Purchase where reference = :reference and deleted = false", Purchase.class)
                        .setParameter("reference", reference)
                        .uniqueResultOptional()
        );
    }

    public List<Purchase> findBySupplier(Supplier supplier) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Purchase where supplier = :supplier and deleted = false order by purchaseDate desc", Purchase.class)
                        .setParameter("supplier", supplier)
                        .list()
        );
    }

    public List<Purchase> findByUser(User user) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Purchase where purchaseUser = :user and deleted = false order by purchaseDate desc", Purchase.class)
                        .setParameter("user", user)
                        .list()
        );
    }

    public List<Purchase> findByStatus(PurchaseStatus status) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Purchase where status = :status and deleted = false order by purchaseDate", Purchase.class)
                        .setParameter("status", status)
                        .list()
        );
    }

    public List<Purchase> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Purchase where purchaseDate between :start and :end and deleted = false order by purchaseDate desc", Purchase.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<Purchase> findPendingReceipts() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Purchase where status in ('ORDERED', 'PARTIAL') and deleted = false order by expectedDeliveryDate", Purchase.class)
                        .list()
        );
    }

    public List<Purchase> findOverdueReceipts() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Purchase where status in ('ORDERED', 'PARTIAL') and expectedDeliveryDate < :today and deleted = false order by expectedDeliveryDate", Purchase.class)
                        .setParameter("today", LocalDate.now())
                        .list()
        );
    }

    public BigDecimal getTotalPurchasesAmount(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select sum(totalAmount) from Purchase where purchaseDate between :start and :end and status = 'RECEIVED' and deleted = false", BigDecimal.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .uniqueResult()
        );
    }

    public long countByStatus(PurchaseStatus status) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select count(*) from Purchase where status = :status and deleted = false", Long.class)
                        .setParameter("status", status)
                        .uniqueResult()
        );
    }

    public String generateNextReference() {
        return executeInTransactionResult(session -> {
            String lastRef = session.createQuery(
                            "select reference from Purchase where reference like 'PO-%' order by id desc", String.class)
                    .setMaxResults(1)
                    .uniqueResult();
            int nextNum = 1;
            if (lastRef != null) {
                try {
                    nextNum = Integer.parseInt(lastRef.substring(3)) + 1;
                } catch (NumberFormatException ignored) {}
            }
            return String.format("PO-%06d", nextNum);
        });
    }
}