package com.stockmaster.repository;

import com.stockmaster.model.Payment;
import com.stockmaster.model.PaymentMethod;
import com.stockmaster.model.PaymentStatus;
import com.stockmaster.model.Sale;
import com.stockmaster.model.Purchase;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository pour la gestion des paiements.
 */
public class PaymentRepository extends BaseRepository<Payment, Long> {

    public PaymentRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Payment.class);
    }

    public List<Payment> findBySale(Sale sale) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Payment where sale = :sale and deleted = false order by paymentDate", Payment.class)
                        .setParameter("sale", sale)
                        .list()
        );
    }

    public List<Payment> findByPurchase(Purchase purchase) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Payment where purchase = :purchase and deleted = false order by paymentDate", Payment.class)
                        .setParameter("purchase", purchase)
                        .list()
        );
    }

    public List<Payment> findByMethod(PaymentMethod method) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Payment where method = :method and deleted = false order by paymentDate desc", Payment.class)
                        .setParameter("method", method)
                        .list()
        );
    }

    public List<Payment> findByStatus(PaymentStatus status) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Payment where status = :status and deleted = false order by paymentDate desc", Payment.class)
                        .setParameter("status", status)
                        .list()
        );
    }

    public List<Payment> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from Payment where date(paymentDate) between :start and :end and deleted = false order by paymentDate desc", Payment.class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }

    public BigDecimal getTotalByMethod(PaymentMethod method, LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select sum(amount) from Payment where method = :method and date(paymentDate) between :start and :end and status = 'COMPLETED' and deleted = false", BigDecimal.class)
                        .setParameter("method", method)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .uniqueResult()
        );
    }

    public List<Object[]> getPaymentsSummaryByMethod(LocalDate startDate, LocalDate endDate) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select method, count(*), sum(amount) from Payment where date(paymentDate) between :start and :end and status = 'COMPLETED' and deleted = false group by method", Object[].class)
                        .setParameter("start", startDate)
                        .setParameter("end", endDate)
                        .list()
        );
    }
}