package com.stockmaster.presentation;

import com.stockmaster.service.ReportService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDate;

/**
 * Contrôleur pour la génération de rapports.
 */
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    private final ReportService reportService;
    private final String reportType;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private ComboBox<String> formatComboBox;

    @FXML
    private Button generateButton;

    @FXML
    private Button exportButton;

    @FXML
    private TextArea previewArea;

    public ReportController(ReportService reportService, String reportType) {
        this.reportService = reportService;
        this.reportType = reportType;
    }

    @FXML
    public void initialize() {
        setupDefaults();
        setupFormatComboBox();
    }

    private void setupDefaults() {
        LocalDate today = LocalDate.now();
        startDatePicker.setValue(today.withDayOfMonth(1));
        endDatePicker.setValue(today);
    }

    private void setupFormatComboBox() {
        formatComboBox.getItems().addAll("Aperçu", "PDF", "Excel");
        formatComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleGenerate() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        if (start == null || end == null) {
            showError("Erreur", "Sélectionnez les dates de début et de fin");
            return;
        }

        if (start.isAfter(end)) {
            showError("Erreur", "La date de début doit être antérieure à la date de fin");
            return;
        }

        try {
            String report = generateReportText(start, end);
            previewArea.setText(report);
        } catch (Exception e) {
            logger.error("Erreur génération rapport", e);
            showError("Erreur", "Impossible de générer le rapport : " + e.getMessage());
        }
    }

    private String generateReportText(LocalDate start, LocalDate end) {
        StringBuilder sb = new StringBuilder();
        sb.append("STOCKMASTER - Rapport ").append(reportType.toUpperCase()).append("\n");
        sb.append("Période : ").append(start).append(" à ").append(end).append("\n");
        sb.append("Généré le : ").append(LocalDate.now()).append("\n");
        sb.append("=".repeat(60)).append("\n\n");

        switch (reportType) {
            case "sales" -> {
                sb.append("RAPPORT DES VENTES\n\n");
                BigDecimal totalSales = reportService.getTotalSalesAmount(start, end);
                BigDecimal totalPaid = reportService.getTotalPaidAmount(start, end);
                sb.append("Total ventes : ").append(formatCurrency(totalSales)).append("\n");
                sb.append("Total payé : ").append(formatCurrency(totalPaid)).append("\n");
                sb.append("Solde dû : ").append(formatCurrency(totalSales.subtract(totalPaid))).append("\n");
            }
            case "stock" -> {
                sb.append("RAPPORT DE STOCK\n\n");
                long productCount = reportService.getProductCount();
                long lowStock = reportService.getLowStockProductCount();
                sb.append("Total produits : ").append(productCount).append("\n");
                sb.append("Produits en stock faible : ").append(lowStock).append("\n");
            }
            case "financial" -> {
                sb.append("RAPPORT FINANCIER\n\n");
                BigDecimal sales = reportService.getTotalSalesAmount(start, end);
                BigDecimal purchases = reportService.getTotalPurchaseAmount(start, end);
                sb.append("Chiffre d'affaires : ").append(formatCurrency(sales)).append("\n");
                sb.append("Achats : ").append(formatCurrency(purchases)).append("\n");
                sb.append("Marge brute : ").append(formatCurrency(sales.subtract(purchases))).append("\n");
            }
            case "movements" -> {
                sb.append("RAPPORT MOUVEMENTS DE STOCK\n\n");
                sb.append("Voir onglet Mouvements pour détails\n");
            }
            default -> sb.append("Type de rapport non reconnu\n");
        }

        return sb.toString();
    }

    @FXML
    private void handleExport() {
        String format = formatComboBox.getValue();
        if ("Aperçu".equals(format)) {
            showError("Erreur", "Sélectionnez un format d'export (PDF ou Excel)");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter le rapport");
        String ext = "PDF".equals(format) ? "pdf" : "xlsx";
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(format.toUpperCase(), "*." + ext));
        fileChooser.setInitialFileName("report_" + reportType + "_" + LocalDate.now() + "." + ext);
        File file = fileChooser.showSaveDialog(exportButton.getScene().getWindow());

        if (file != null) {
            showInfo("Export", "Export " + format + " vers " + file.getName() + " - à implémenter (JasperReports)");
        }
    }

    private String formatCurrency(java.math.BigDecimal amount) {
        if (amount == null) return "0,00 €";
        return String.format("%,.2f €", amount).replace(",", " ").replace(".", ",");
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}