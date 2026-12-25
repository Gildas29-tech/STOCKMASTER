package com.stockmaster.service;

import com.stockmaster.model.*;
import com.stockmaster.repository.PaymentRepository;
import com.stockmaster.service.AuditLogService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service pour la gestion des paiements.
 */
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AuditLogService auditLogService;

    public PaymentService(PaymentRepository paymentRepository, AuditLogService auditLogService) {
        this.paymentRepository = paymentRepository;
        this.auditLogService = auditLogService;
    }

    public Payment createPayment(Sale sale, PaymentMethod method, BigDecimal amount, User user) {
        Payment payment = new Payment();
        payment.setSale(sale);
        payment.setMethod(method);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setReceivedBy(user);

        Payment saved = paymentRepository.save(payment);
        return saved;
    }

    public Payment createPayment(Purchase purchase, PaymentMethod method, BigDecimal amount, User user) {
        Payment payment = new Payment();
        payment.setPurchase(purchase);
        payment.setMethod(method);
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setReceivedBy(user);

        Payment saved = paymentRepository.save(payment);
        return saved;
    }

    public Payment createRefund(Sale sale, BigDecimal amount, String reason, User user) {
        Payment payment = new Payment();
        payment.setSale(sale);
        payment.setMethod(PaymentMethod.CASH); // Par défaut, à adapter selon le mode original
        payment.setAmount(amount.negate());
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setReceivedBy(user);
        payment.setNotes("Remboursement : " + reason);

        return paymentRepository.save(payment);
    }

    public List<Payment> findBySale(Sale sale) {
        return paymentRepository.findBySale(sale);
    }

    public List<Payment> findByPurchase(Purchase purchase) {
        return paymentRepository.findByPurchase(purchase);
    }

    public List<Payment> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByDateRange(startDate, endDate);
    }

    public BigDecimal getTotalByMethod(PaymentMethod method, LocalDate startDate, LocalDate endDate) {
        return paymentRepository.getTotalByMethod(method, startDate, endDate);
    }

    public List<Object[]> getPaymentsSummaryByMethod(LocalDate startDate, LocalDate endDate) {
        return paymentRepository.getPaymentsSummaryByMethod(startDate, endDate);
    }
}