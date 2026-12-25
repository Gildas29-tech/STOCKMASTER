package com.stockmaster.repository;

import com.stockmaster.model.Customer;
import com.stockmaster.model.Sale;
import com.stockmaster.model.SaleStatus;
import com.stockmaster.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des ventes.
 */
public class SaleRepository extends BaseRepository<Sale, Long> {

    public SaleRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Sale.class);
    }

    public Optional<Sale> findByInvoiceNumber(String invoiceNumber) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Sale where invoiceNumber = :invoiceNumber and deleted = false", Sale.class)
                        .setParameter("invoiceNumber", invoiceNumber)
                        .uniqueResultOptional()
        );
    }

    public List<Sale> findByCustomer(Customer customer) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Sale where customer = :customer and deleted = false order by saleDate desc", Sale.class)
                        .setParameter("customer", customer)
                        .list()
        );
    }

    public List<Sale> findByUser(User user) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Sale where salesUser = :user and deleted = false order by saleDate desc", Sale.class)
                        .setParameter("user", user)
                        .list()
        );
    }

    public List<Sale> findByStatus(SaleStatus status) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Sale where status = :status and deleted = false order by saleDate desc", Sale.class)
                        .setParameter("status", status)
                        .list()
        );
    }

    public List<Sale> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Sale where date(saleDate) between :start and :end and deleted = false order by saleDate desc", Sale.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<Sale> findTodaysSales() {
        LocalDate today = LocalDate.now();
        return findByDateRange(today, today);
    }

    public List<Sale> findUnpaidSales() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Sale where paidAmount < totalAmount and status = 'COMPLETED' and deleted = false order by saleDate", Sale.class)
                        .list()
        );
    }

    public BigDecimal getTotalSalesAmount(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select sum(totalAmount) from Sale where date(saleDate) between :start and :end and status = 'COMPLETED' and deleted = false", BigDecimal.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .uniqueResult()
        );
    }

    public BigDecimal getTotalPaidAmount(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select sum(paidAmount) from Sale where date(saleDate) between :start and :end and status = 'COMPLETED' and deleted = false", BigDecimal.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .uniqueResult()
        );
    }

    public long countByStatus(SaleStatus status) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select count(*) from Sale where status = :status and deleted = false", Long.class)
                        .setParameter("status", status)
                        .uniqueResult()
        );
    }

    public long countTodaysSales() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select count(*) from Sale where date(saleDate) = :today and deleted = false", Long.class)
                        .setParameter("today", LocalDate.now())
                        .uniqueResult()
        );
    }

    public String generateNextInvoiceNumber() {
        return executeInTransactionResult(session -> {
            String lastRef = session.createQuery(
                            "select invoiceNumber from Sale where invoiceNumber like 'INV-%' order by id desc", String.class)
                    .setMaxResults(1)
                    .uniqueResult();
            int nextNum = 1;
            if (lastRef != null) {
                try {
                    nextNum = Integer.parseInt(lastRef.substring(4)) + 1;
                } catch (NumberFormatException ignored) {}
            }
            return String.format("INV-%06d", nextNum);
        });
    }

    public List<Object[]> getDailySalesReport(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select date(saleDate), count(*), sum(totalAmount) from Sale where date(saleDate) between :start and :end and status = 'COMPLETED' and deleted = false group by date(saleDate) order by date(saleDate)", Object[].class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public List<Object[]> getSalesByUserReport(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select salesUser, count(*), sum(totalAmount) from Sale where date(saleDate) between :start and :end and status = 'COMPLETED' and deleted = false group by salesUser order by sum(totalAmount) desc", Object[].class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }
}