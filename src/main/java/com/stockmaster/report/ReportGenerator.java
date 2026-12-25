package com.stockmaster.report;

import com.stockmaster.model.*;
import com.stockmaster.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Générateur de rapports.
 */
public class ReportGenerator {

    // ========== Classes de rapport ==========

    public static class SalesReport {
        public LocalDate date;
        public long totalSales;
        public BigDecimal totalAmount;
        public BigDecimal totalPaid;
        public BigDecimal totalDiscount;
        public BigDecimal totalTax;
        public Map<String, BigDecimal> salesByHour;
        public List<SaleSummary> sales;

        public static class SaleSummary {
            public String invoiceNumber;
            public LocalDateTime dateTime;
            public String customerName;
            public BigDecimal amount;
            public BigDecimal paid;
            public SaleStatus status;
        }
    }

    public static class SalesByUserReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public List<UserSales> userSales;

        public static class UserSales {
            public String username;
            public String fullName;
            public long salesCount;
            public BigDecimal totalAmount;
            public BigDecimal avgAmount;
        }
    }

    public static class SalesByCategoryReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public List<CategorySales> categorySales;

        public static class CategorySales {
            public String categoryName;
            public long itemsSold;
            public BigDecimal totalAmount;
            public BigDecimal totalMargin;
        }
    }

    public static class TopProductsReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public List<ProductSales> topProducts;

        public static class ProductSales {
            public String sku;
            public String name;
            public String category;
            public long quantitySold;
            public BigDecimal totalRevenue;
            public BigDecimal avgPrice;
        }
    }

    public static class StockReport {
        public LocalDateTime generatedAt;
        public long totalProducts;
        public long activeProducts;
        public long lowStockProducts;
        public long outOfStockProducts;
        public BigDecimal totalStockValue;
        public List<ProductStockInfo> products;

        public static class ProductStockInfo {
            public String sku;
            public String name;
            public String category;
            public int quantity;
            public int reserved;
            public int available;
            public int alertThreshold;
            public BigDecimal purchasePrice;
            public BigDecimal stockValue;
            public boolean lowStock;
            public boolean outOfStock;
        }
    }

    public static class LowStockReport {
        public LocalDateTime generatedAt;
        public List<ProductStockInfo> products;

        public static class ProductStockInfo {
            public String sku;
            public String name;
            public String category;
            public int quantity;
            public int alertThreshold;
            public int shortage;
            public String supplier;
        }
    }

    public static class StockValueReport {
        public LocalDateTime generatedAt;
        public BigDecimal totalValue;
        public List<CategoryValue> byCategory;

        public static class CategoryValue {
            public String categoryName;
            public long productCount;
            public BigDecimal totalValue;
        }
    }

    public static class StockMovementReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public List<MovementSummary> movements;

        public static class MovementSummary {
            public LocalDateTime date;
            public String productSku;
            public String productName;
            public MovementType type;
            public int quantity;
            public int quantityBefore;
            public int quantityAfter;
            public String reference;
            public String user;
        }
    }

    public static class PurchaseReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public long totalPurchases;
        public BigDecimal totalAmount;
        public List<PurchaseSummary> purchases;

        public static class PurchaseSummary {
            public String reference;
            public LocalDate date;
            public String supplier;
            public PurchaseStatus status;
            public BigDecimal totalAmount;
            public int itemsCount;
        }
    }

    public static class SupplierPerformanceReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public List<SupplierPerformance> suppliers;

        public static class SupplierPerformance {
            public String name;
            public long ordersCount;
            public BigDecimal totalAmount;
            public BigDecimal avgOrderValue;
            public long onTimeDeliveries;
            public long lateDeliveries;
        }
    }

    public static class CustomerReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public long totalCustomers;
        public long activeCustomers;
        public BigDecimal totalRevenue;
        public List<CustomerSummary> customers;

        public static class CustomerSummary {
            public String code;
            public String name;
            public String email;
            public long ordersCount;
            public BigDecimal totalSpent;
            public BigDecimal currentBalance;
            public LocalDate lastOrderDate;
        }
    }

    public static class TopCustomersReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public List<CustomerSummary> topCustomers;

        public static class CustomerSummary {
            public String code;
            public String name;
            public long ordersCount;
            public BigDecimal totalSpent;
            public BigDecimal avgOrderValue;
        }
    }

    public static class FinancialSummaryReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public BigDecimal totalSales;
        public BigDecimal totalPurchases;
        public BigDecimal grossMargin;
        public BigDecimal totalPayments;
        public BigDecimal outstandingReceivables;
        public BigDecimal outstandingPayables;
    }

    public static class PaymentMethodsReport {
        public LocalDate startDate;
        public LocalDate endDate;
        public List<MethodSummary> methods;

        public static class MethodSummary {
            public PaymentMethod method;
            public long count;
            public BigDecimal totalAmount;
        }
    }

    // ========== Méthodes de génération ==========

    public SalesReport generateDailySalesReport(SaleRepository saleRepository, LocalDate date) {
        SalesReport report = new SalesReport();
        report.date = date;
        report.sales = new ArrayList<>();

        List<Object[]> dailyData = saleRepository.getDailySalesReport(date, date);
        if (!dailyData.isEmpty()) {
            Object[] row = dailyData.get(0);
            report.totalSales = ((Number) row[1]).longValue();
            report.totalAmount = (BigDecimal) row[2];
        }

        List<Sale> sales = saleRepository.findByDateRange(date, date);
        for (Sale sale : sales) {
            SalesReport.SaleSummary summary = new SalesReport.SaleSummary();
            summary.invoiceNumber = sale.getInvoiceNumber();
            summary.dateTime = sale.getSaleDate();
            summary.customerName = sale.getCustomer() != null ? sale.getCustomer().getFullName() : "Client occasionnel";
            summary.amount = sale.getTotalAmount();
            summary.paid = sale.getPaidAmount();
            summary.status = sale.getStatus();
            report.sales.add(summary);
        }

        return report;
    }

    public SalesReport generatePeriodSalesReport(SaleRepository saleRepository, LocalDate startDate, LocalDate endDate) {
        SalesReport report = new SalesReport();
        report.date = startDate;
        report.sales = new ArrayList<>();

        List<Object[]> dailyData = saleRepository.getDailySalesReport(startDate, endDate);
        for (Object[] row : dailyData) {
            report.totalSales += ((Number) row[1]).longValue();
            report.totalAmount = report.totalAmount.add((BigDecimal) row[2]);
        }

        List<Sale> sales = saleRepository.findByDateRange(startDate, endDate);
        for (Sale sale : sales) {
            SalesReport.SaleSummary summary = new SalesReport.SaleSummary();
            summary.invoiceNumber = sale.getInvoiceNumber();
            summary.dateTime = sale.getSaleDate();
            summary.customerName = sale.getCustomer() != null ? sale.getCustomer().getFullName() : "Client occasionnel";
            summary.amount = sale.getTotalAmount();
            summary.paid = sale.getPaidAmount();
            summary.status = sale.getStatus();
            report.sales.add(summary);
        }

        return report;
    }

    public SalesByUserReport generateSalesByUserReport(SaleRepository saleRepository, LocalDate startDate, LocalDate endDate) {
        SalesByUserReport report = new SalesByUserReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.userSales = new ArrayList<>();

        List<Object[]> data = saleRepository.getSalesByUserReport(startDate, endDate);
        for (Object[] row : data) {
            User user = (User) row[0];
            SalesByUserReport.UserSales us = new SalesByUserReport.UserSales();
            us.username = user.getUsername();
            us.fullName = user.getFullName();
            us.salesCount = ((Number) row[1]).longValue();
            us.totalAmount = (BigDecimal) row[2];
            us.avgAmount = us.salesCount > 0 ? us.totalAmount.divide(BigDecimal.valueOf(us.salesCount), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO;
            report.userSales.add(us);
        }

        return report;
    }

    public SalesByCategoryReport generateSalesByCategoryReport(SaleRepository saleRepository, ProductRepository productRepository, LocalDate startDate, LocalDate endDate) {
        SalesByCategoryReport report = new SalesByCategoryReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.categorySales = new ArrayList<>();

        List<Sale> sales = saleRepository.findByDateRange(startDate, endDate);
        Map<String, SalesByCategoryReport.CategorySales> categoryMap = new HashMap<>();

        for (Sale sale : sales) {
            if (sale.getStatus() != SaleStatus.COMPLETED) continue;
            for (SaleItem item : sale.getItems()) {
                String catName = item.getProduct().getCategory() != null ? item.getProduct().getCategory().getName() : "Sans catégorie";
                categoryMap.computeIfAbsent(catName, k -> {
                    SalesByCategoryReport.CategorySales cs = new SalesByCategoryReport.CategorySales();
                    cs.categoryName = k;
                    cs.itemsSold = 0;
                    cs.totalAmount = BigDecimal.ZERO;
                    cs.totalMargin = BigDecimal.ZERO;
                    return cs;
                });

                SalesByCategoryReport.CategorySales cs = categoryMap.get(catName);
                cs.itemsSold += item.getQuantity();
                cs.totalAmount = cs.totalAmount.add(item.getLineTotal());
                BigDecimal margin = item.getUnitPrice().subtract(item.getProduct().getPurchasePrice())
                        .multiply(BigDecimal.valueOf(item.getQuantity()));
                cs.totalMargin = cs.totalMargin.add(margin);
            }
        }

        report.categorySales.addAll(categoryMap.values());
        return report;
    }

    public TopProductsReport generateTopProductsReport(SaleRepository saleRepository, ProductRepository productRepository, LocalDate startDate, LocalDate endDate, int limit) {
        TopProductsReport report = new TopProductsReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.topProducts = new ArrayList<>();

        List<Sale> sales = saleRepository.findByDateRange(startDate, endDate);
        Map<Long, TopProductsReport.ProductSales> productMap = new HashMap<>();

        for (Sale sale : sales) {
            if (sale.getStatus() != SaleStatus.COMPLETED) continue;
            for (SaleItem item : sale.getItems()) {
                Product product = item.getProduct();
                productMap.computeIfAbsent(product.getId(), k -> {
                    TopProductsReport.ProductSales ps = new TopProductsReport.ProductSales();
                    ps.sku = product.getSku();
                    ps.name = product.getName();
                    ps.category = product.getCategory() != null ? product.getCategory().getName() : "Sans catégorie";
                    ps.quantitySold = 0;
                    ps.totalRevenue = BigDecimal.ZERO;
                    return ps;
                });

                TopProductsReport.ProductSales ps = productMap.get(product.getId());
                ps.quantitySold += item.getQuantity();
                ps.totalRevenue = ps.totalRevenue.add(item.getLineTotal());
            }
        }

        report.topProducts = productMap.values().stream()
                .sorted((a, b) -> Long.compare(b.quantitySold, a.quantitySold))
                .limit(limit)
                .peek(ps -> ps.avgPrice = ps.quantitySold > 0 ? ps.totalRevenue.divide(BigDecimal.valueOf(ps.quantitySold), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO)
                .toList();

        return report;
    }

    public StockReport generateStockReport(ProductRepository productRepository) {
        StockReport report = new StockReport();
        report.generatedAt = LocalDateTime.now();
        report.products = new ArrayList<>();

        List<Product> products = productRepository.findAll();
        report.totalProducts = products.size();
        report.activeProducts = (long) products.stream().filter(Product::isActive).count();
        report.lowStockProducts = productRepository.countLowStock();
        report.outOfStockProducts = productRepository.countOutOfStock();
        report.totalStockValue = productRepository.getTotalStockValue();

        for (Product product : products) {
            StockReport.ProductStockInfo info = new StockReport.ProductStockInfo();
            info.sku = product.getSku();
            info.name = product.getName();
            info.category = product.getCategory() != null ? product.getCategory().getName() : "Sans catégorie";
            info.quantity = product.getQuantityInStock();
            info.reserved = product.getReservedQuantity();
            info.available = product.getAvailableQuantity();
            info.alertThreshold = product.getAlertThreshold();
            info.purchasePrice = product.getPurchasePrice();
            info.stockValue = product.getStockValue();
            info.lowStock = product.isLowStock();
            info.outOfStock = product.isOutOfStock();
            report.products.add(info);
        }

        return report;
    }

    public LowStockReport generateLowStockReport(ProductRepository productRepository) {
        LowStockReport report = new LowStockReport();
        report.generatedAt = LocalDateTime.now();
        report.products = new ArrayList<>();

        List<Product> products = productRepository.findLowStockProducts();
        for (Product product : products) {
            LowStockReport.ProductStockInfo info = new LowStockReport.ProductStockInfo();
            info.sku = product.getSku();
            info.name = product.getName();
            info.category = product.getCategory() != null ? product.getCategory().getName() : "Sans catégorie";
            info.quantity = product.getAvailableQuantity();
            info.alertThreshold = product.getAlertThreshold();
            info.shortage = product.getAlertThreshold() - product.getAvailableQuantity();
            info.supplier = product.getSupplier() != null ? product.getSupplier().getName() : "N/A";
            report.products.add(info);
        }

        return report;
    }

    public StockValueReport generateStockValueReport(ProductRepository productRepository) {
        StockValueReport report = new StockValueReport();
        report.generatedAt = LocalDateTime.now();
        report.totalValue = productRepository.getTotalStockValue();
        report.byCategory = new ArrayList<>();

        List<Product> products = productRepository.findAll();
        Map<String, StockValueReport.CategoryValue> categoryMap = new HashMap<>();

        for (Product product : products) {
            String catName = product.getCategory() != null ? product.getCategory().getName() : "Sans catégorie";
            categoryMap.computeIfAbsent(catName, k -> {
                StockValueReport.CategoryValue cv = new StockValueReport.CategoryValue();
                cv.categoryName = k;
                cv.productCount = 0;
                cv.totalValue = BigDecimal.ZERO;
                return cv;
            });

            StockValueReport.CategoryValue cv = categoryMap.get(catName);
            cv.productCount++;
            cv.totalValue = cv.totalValue.add(product.getStockValue());
        }

        report.byCategory.addAll(categoryMap.values());
        return report;
    }

    public StockMovementReport generateStockMovementReport(StockMovementRepository movementRepository, ProductRepository productRepository, LocalDate startDate, LocalDate endDate) {
        StockMovementReport report = new StockMovementReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.movements = new ArrayList<>();

        List<StockMovement> movements = movementRepository.findByDateRange(startDate, endDate);
        for (StockMovement movement : movements) {
            StockMovementReport.MovementSummary ms = new StockMovementReport.MovementSummary();
            ms.date = movement.getMovementDate();
            ms.productSku = movement.getProduct().getSku();
            ms.productName = movement.getProduct().getName();
            ms.type = movement.getMovementType();
            ms.quantity = movement.getQuantity();
            ms.quantityBefore = movement.getQuantityBefore();
            ms.quantityAfter = movement.getQuantityAfter();
            ms.reference = movement.getReferenceNumber();
            ms.user = movement.getUser() != null ? movement.getUser().getFullName() : "Système";
            report.movements.add(ms);
        }

        return report;
    }

    public PurchaseReport generatePurchaseReport(PurchaseRepository purchaseRepository, SupplierRepository supplierRepository, LocalDate startDate, LocalDate endDate) {
        PurchaseReport report = new PurchaseReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.purchases = new ArrayList<>();

        List<Purchase> purchases = purchaseRepository.findByDateRange(startDate, endDate);
        report.totalPurchases = purchases.size();
        report.totalAmount = purchases.stream()
                .map(Purchase::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (Purchase purchase : purchases) {
            PurchaseReport.PurchaseSummary ps = new PurchaseReport.PurchaseSummary();
            ps.reference = purchase.getReference();
            ps.date = purchase.getPurchaseDate();
            ps.supplier = purchase.getSupplier().getName();
            ps.status = purchase.getStatus();
            ps.totalAmount = purchase.getTotalAmount();
            ps.itemsCount = purchase.getItems().size();
            report.purchases.add(ps);
        }

        return report;
    }

    public SupplierPerformanceReport generateSupplierPerformanceReport(PurchaseRepository purchaseRepository, SupplierRepository supplierRepository, LocalDate startDate, LocalDate endDate) {
        SupplierPerformanceReport report = new SupplierPerformanceReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.suppliers = new ArrayList<>();

        List<Purchase> purchases = purchaseRepository.findByDateRange(startDate, endDate);
        Map<Long, SupplierPerformanceReport.SupplierPerformance> supplierMap = new HashMap<>();

        for (Purchase purchase : purchases) {
            Supplier supplier = purchase.getSupplier();
            supplierMap.computeIfAbsent(supplier.getId(), k -> {
                SupplierPerformanceReport.SupplierPerformance sp = new SupplierPerformanceReport.SupplierPerformance();
                sp.name = supplier.getName();
                sp.ordersCount = 0;
                sp.totalAmount = BigDecimal.ZERO;
                sp.onTimeDeliveries = 0;
                sp.lateDeliveries = 0;
                return sp;
            });

            SupplierPerformanceReport.SupplierPerformance sp = supplierMap.get(supplier.getId());
            sp.ordersCount++;
            sp.totalAmount = sp.totalAmount.add(purchase.getTotalAmount());

            if (purchase.getStatus() == PurchaseStatus.RECEIVED) {
                if (purchase.getActualDeliveryDate() != null && purchase.getExpectedDeliveryDate() != null) {
                    if (purchase.getActualDeliveryDate().isAfter(purchase.getExpectedDeliveryDate())) {
                        sp.lateDeliveries++;
                    } else {
                        sp.onTimeDeliveries++;
                    }
                }
            }
        }

        for (SupplierPerformanceReport.SupplierPerformance sp : supplierMap.values()) {
            sp.avgOrderValue = sp.ordersCount > 0 ? sp.totalAmount.divide(BigDecimal.valueOf(sp.ordersCount), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO;
        }

        report.suppliers.addAll(supplierMap.values());
        return report;
    }

    public CustomerReport generateCustomerReport(SaleRepository saleRepository, CustomerRepository customerRepository, LocalDate startDate, LocalDate endDate) {
        CustomerReport report = new CustomerReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.customers = new ArrayList<>();

        List<Customer> customers = customerRepository.findAll();
        report.totalCustomers = customers.size();
        report.activeCustomers = (long) customers.stream().filter(Customer::isActive).count();

        List<Sale> sales = saleRepository.findByDateRange(startDate, endDate);
        report.totalRevenue = sales.stream()
                .filter(s -> s.getStatus() == SaleStatus.COMPLETED)
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (Customer customer : customers) {
            List<Sale> customerSales = sales.stream()
                    .filter(s -> s.getCustomer() != null && s.getCustomer().getId().equals(customer.getId()))
                    .toList();

            CustomerReport.CustomerSummary cs = new CustomerReport.CustomerSummary();
            cs.code = customer.getCode();
            cs.name = customer.getFullName();
            cs.email = customer.getEmail();
            cs.ordersCount = (long) customerSales.size();
            cs.totalSpent = customerSales.stream()
                    .filter(s -> s.getStatus() == SaleStatus.COMPLETED)
                    .map(Sale::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            cs.currentBalance = customer.getCurrentBalance();
            cs.lastOrderDate = customerSales.stream()
                    .map(Sale::getSaleDate)
                    .max(LocalDateTime::compareTo)
                    .map(LocalDateTime::toLocalDate)
                    .orElse(null);

            report.customers.add(cs);
        }

        return report;
    }

    public TopCustomersReport generateTopCustomersReport(SaleRepository saleRepository, CustomerRepository customerRepository, LocalDate startDate, LocalDate endDate, int limit) {
        TopCustomersReport report = new TopCustomersReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.topCustomers = new ArrayList<>();

        List<Sale> sales = saleRepository.findByDateRange(startDate, endDate);
        Map<Long, TopCustomersReport.CustomerSummary> customerMap = new HashMap<>();

        for (Sale sale : sales) {
            if (sale.getStatus() != SaleStatus.COMPLETED || sale.getCustomer() == null) continue;
            Customer customer = sale.getCustomer();
            customerMap.computeIfAbsent(customer.getId(), k -> {
                TopCustomersReport.CustomerSummary cs = new TopCustomersReport.CustomerSummary();
                cs.code = customer.getCode();
                cs.name = customer.getFullName();
                cs.ordersCount = 0;
                cs.totalSpent = BigDecimal.ZERO;
                return cs;
            });

            TopCustomersReport.CustomerSummary cs = customerMap.get(customer.getId());
            cs.ordersCount++;
            cs.totalSpent = cs.totalSpent.add(sale.getTotalAmount());
        }

        report.topCustomers = customerMap.values().stream()
                .sorted((a, b) -> b.totalSpent.compareTo(a.totalSpent))
                .limit(limit)
                .peek(cs -> cs.avgOrderValue = cs.ordersCount > 0 ? cs.totalSpent.divide(BigDecimal.valueOf(cs.ordersCount), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO)
                .toList();

        return report;
    }

    public FinancialSummaryReport generateFinancialSummary(SaleRepository saleRepository, PurchaseRepository purchaseRepository, PaymentRepository paymentRepository, LocalDate startDate, LocalDate endDate) {
        FinancialSummaryReport report = new FinancialSummaryReport();
        report.startDate = startDate;
        report.endDate = endDate;

        report.totalSales = saleRepository.getTotalSalesAmount(startDate, endDate);
        report.totalPurchases = purchaseRepository.getTotalPurchasesAmount(startDate, endDate);
        report.grossMargin = report.totalSales.subtract(report.totalPurchases);
        report.totalPayments = paymentRepository.findByDateRange(startDate, endDate).stream()
                .filter(p -> p.getStatus() == PaymentStatus.COMPLETED)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return report;
    }

    public PaymentMethodsReport generatePaymentMethodsReport(PaymentRepository paymentRepository, LocalDate startDate, LocalDate endDate) {
        PaymentMethodsReport report = new PaymentMethodsReport();
        report.startDate = startDate;
        report.endDate = endDate;
        report.methods = new ArrayList<>();

        List<Object[]> data = paymentRepository.getPaymentsSummaryByMethod(startDate, endDate);
        for (Object[] row : data) {
            PaymentMethodsReport.MethodSummary ms = new PaymentMethodsReport.MethodSummary();
            ms.method = (PaymentMethod) row[0];
            ms.count = ((Number) row[1]).longValue();
            ms.totalAmount = (BigDecimal) row[2];
            report.methods.add(ms);
        }

        return report;
    }
}