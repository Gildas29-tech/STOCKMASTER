package com.stockmaster.presentation;

import com.stockmaster.service.SaleService;
import com.stockmaster.service.ProductService;
import com.stockmaster.service.PurchaseService;
import com.stockmaster.service.ReportService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrôleur pour le tableau de bord.
 */
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    private final ReportService reportService;

    @FXML
    private GridPane dashboardGrid;

    @FXML
    private Label totalSalesLabel;

    @FXML
    private Label totalPurchasesLabel;

    @FXML
    private Label totalProductsLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private Label pendingReceiptsLabel;

    @FXML
    private Label unpaidInvoicesLabel;

    @FXML
    private Label todaysSalesLabel;

    @FXML
    private Label todaysPurchasesLabel;

    @FXML
    private Button refreshButton;

    public DashboardController(ReportService reportService) {
        this.reportService = reportService;
    }

    @FXML
    public void initialize() {
        loadDashboardData();
    }

    @FXML
    private void handleRefresh() {
        loadDashboardData();
    }

    private void loadDashboardData() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate startOfMonth = today.withDayOfMonth(1);

            // Ventes du mois
            BigDecimal monthlySales = reportService.getTotalSalesAmount(startOfMonth, today);
            totalSalesLabel.setText(formatCurrency(monthlySales));

            // Achats du mois
            BigDecimal monthlyPurchases = reportService.getTotalPurchaseAmount(startOfMonth, today);
            totalPurchasesLabel.setText(formatCurrency(monthlyPurchases));

            // Nombre de produits
            long productCount = reportService.getProductCount();
            totalProductsLabel.setText(String.valueOf(productCount));

            // Produits en stock faible
            long lowStockCount = reportService.getLowStockProductCount();
            lowStockLabel.setText(String.valueOf(lowStockCount));
            if (lowStockCount > 0) {
                lowStockLabel.getStyleClass().add("warning-text");
            }

            // Réceptions en attente
            long pendingCount = reportService.getPendingReceiptsCount();
            pendingReceiptsLabel.setText(String.valueOf(pendingCount));

            // Factures impayées
            long unpaidCount = reportService.getUnpaidInvoicesCount();
            unpaidInvoicesLabel.setText(String.valueOf(unpaidCount));

            // Ventes du jour
            BigDecimal todaysSales = reportService.getTotalSalesAmount(today, today);
            todaysSalesLabel.setText(formatCurrency(todaysSales));

            // Achats du jour
            BigDecimal todaysPurchases = reportService.getTotalPurchaseAmount(today, today);
            todaysPurchasesLabel.setText(formatCurrency(todaysPurchases));

        } catch (Exception e) {
            logger.error("Erreur lors du chargement du tableau de bord", e);
        }
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "0,00 €";
        return String.format("%,.2f €", amount).replace(",", " ").replace(".", ",");
    }
}