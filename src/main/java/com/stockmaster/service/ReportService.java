package com.stockmaster.service;

import com.stockmaster.model.*;
import com.stockmaster.repository.*;
import com.stockmaster.report.ReportGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Service pour la génération de rapports.
 */
public class ReportService {

    private final SaleRepository saleRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final PaymentRepository paymentRepository;
    private final StockMovementRepository stockMovementRepository;
    private final AuditLogRepository auditLogRepository;
    private final ReportGenerator reportGenerator;

    public ReportService(SaleRepository saleRepository,
                         PurchaseRepository purchaseRepository,
                         ProductRepository productRepository,
                         CustomerRepository customerRepository,
                         SupplierRepository supplierRepository,
                         PaymentRepository paymentRepository,
                         StockMovementRepository stockMovementRepository,
                         AuditLogRepository auditLogRepository,
                         ReportGenerator reportGenerator) {
        this.saleRepository = saleRepository;
        this.purchaseRepository = purchaseRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.paymentRepository = paymentRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.auditLogRepository = auditLogRepository;
        this.reportGenerator = reportGenerator;
    }

    // ========== Rapports de ventes ==========

    public ReportGenerator.SalesReport generateDailySalesReport(LocalDate date) {
        return reportGenerator.generateDailySalesReport(saleRepository, date);
    }

    public ReportGenerator.SalesReport generatePeriodSalesReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generatePeriodSalesReport(saleRepository, startDate, endDate);
    }

    public ReportGenerator.SalesByUserReport generateSalesByUserReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generateSalesByUserReport(saleRepository, startDate, endDate);
    }

    public ReportGenerator.SalesByCategoryReport generateSalesByCategoryReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generateSalesByCategoryReport(saleRepository, productRepository, startDate, endDate);
    }

    public ReportGenerator.TopProductsReport generateTopProductsReport(LocalDate startDate, LocalDate endDate, int limit) {
        return reportGenerator.generateTopProductsReport(saleRepository, productRepository, startDate, endDate, limit);
    }

    // ========== Rapports de stock ==========

    public ReportGenerator.StockReport generateStockReport() {
        return reportGenerator.generateStockReport(productRepository);
    }

    public ReportGenerator.LowStockReport generateLowStockReport() {
        return reportGenerator.generateLowStockReport(productRepository);
    }

    public ReportGenerator.StockValueReport generateStockValueReport() {
        return reportGenerator.generateStockValueReport(productRepository);
    }

    public ReportGenerator.StockMovementReport generateStockMovementReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generateStockMovementReport(stockMovementRepository, productRepository, startDate, endDate);
    }

    // ========== Rapports d'approvisionnement ==========

    public ReportGenerator.PurchaseReport generatePurchaseReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generatePurchaseReport(purchaseRepository, supplierRepository, startDate, endDate);
    }

    public ReportGenerator.SupplierPerformanceReport generateSupplierPerformanceReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generateSupplierPerformanceReport(purchaseRepository, supplierRepository, startDate, endDate);
    }

    // ========== Rapports clients ==========

    public ReportGenerator.CustomerReport generateCustomerReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generateCustomerReport(saleRepository, customerRepository, startDate, endDate);
    }

    public ReportGenerator.TopCustomersReport generateTopCustomersReport(LocalDate startDate, LocalDate endDate, int limit) {
        return reportGenerator.generateTopCustomersReport(saleRepository, customerRepository, startDate, endDate, limit);
    }

    // ========== Rapports financiers ==========

    public ReportGenerator.FinancialSummaryReport generateFinancialSummary(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generateFinancialSummary(
                saleRepository, purchaseRepository, paymentRepository, startDate, endDate);
    }

    public ReportGenerator.PaymentMethodsReport generatePaymentMethodsReport(LocalDate startDate, LocalDate endDate) {
        return reportGenerator.generatePaymentMethodsReport(paymentRepository, startDate, endDate);
    }

    // ========== Tableau de bord ==========

    public DashboardData getDashboardData() {
        DashboardData data = new DashboardData();
        data.totalProducts = productRepository.count();
        data.totalCategories = 0; // À implémenter avec CategoryRepository
        data.totalSuppliers = supplierRepository.count();
        data.totalCustomers = customerRepository.count();
        data.stockValue = productRepository.getTotalStockValue();
        data.lowStockCount = productRepository.countLowStock();
        data.outOfStockCount = productRepository.countOutOfStock();
        data.todaysSalesCount = saleRepository.countTodaysSales();
        data.todaysSalesAmount = saleRepository.getTotalSalesAmount(LocalDate.now(), LocalDate.now());
        data.todaysPurchasesAmount = purchaseRepository.getTotalPurchasesAmount(LocalDate.now(), LocalDate.now());
        return data;
    }

    public static class DashboardData {
        public long totalProducts;
        public long totalCategories;
        public long totalSuppliers;
        public long totalCustomers;
        public BigDecimal stockValue;
        public long lowStockCount;
        public long outOfStockCount;
        public long todaysSalesCount;
        public BigDecimal todaysSalesAmount;
        public BigDecimal todaysPurchasesAmount;
    }

    // ========== Méthodes pour le tableau de bord ==========

    public BigDecimal getTotalSalesAmount(LocalDate startDate, LocalDate endDate) {
        return saleRepository.getTotalSalesAmount(startDate, endDate);
    }

    public BigDecimal getTotalPurchaseAmount(LocalDate startDate, LocalDate endDate) {
        return purchaseRepository.getTotalPurchasesAmount(startDate, endDate);
    }

    public long getProductCount() {
        return productRepository.count();
    }

    public long getLowStockProductCount() {
        return productRepository.countLowStock();
    }

    public long getPendingReceiptsCount() {
        return purchaseRepository.countByStatus(PurchaseStatus.ORDERED) + purchaseRepository.countByStatus(PurchaseStatus.PARTIAL);
    }

    public long getUnpaidInvoicesCount() {
        return saleRepository.countByStatus(SaleStatus.COMPLETED) - saleRepository.countByStatus(SaleStatus.PAID);
    }

    public BigDecimal getTotalPaidAmount(LocalDate startDate, LocalDate endDate) {
        return saleRepository.getTotalPaidAmount(startDate, endDate);
    }
}