package com.stockmaster.presentation;

import com.stockmaster.model.Product;
import com.stockmaster.service.ProductService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrôleur pour les alertes de stock.
 */
public class StockAlertsController {

    private static final Logger logger = LoggerFactory.getLogger(StockAlertsController.class);

    private final ProductService productService;

    @FXML
    private TableView<Product> alertsTable;

    @FXML
    private TableColumn<Product, String> codeColumn;

    @FXML
    private TableColumn<Product, String> nameColumn;

    @FXML
    private TableColumn<Product, String> categoryColumn;

    @FXML
    private TableColumn<Product, Integer> currentStockColumn;

    @FXML
    private TableColumn<Product, Integer> minStockColumn;

    @FXML
    private TableColumn<Product, Integer> maxStockColumn;

    @FXML
    private TableColumn<Product, String> statusColumn;

    @FXML
    private ComboBox<String> filterComboBox;

    @FXML
    private Button refreshButton;

    @FXML
    private Button reorderButton;

    private ObservableList<Product> alertsList = FXCollections.observableArrayList();

    public StockAlertsController(ProductService productService) {
        this.productService = productService;
    }

    @FXML
    public void initialize() {
        setupTable();
        setupFilter();
        loadAlerts();
    }

    private void setupTable() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(cellData -> {
            var cat = cellData.getValue().getCategory();
            return new SimpleStringProperty(cat != null ? cat.getName() : "");
        });
        currentStockColumn.setCellValueFactory(new PropertyValueFactory<>("currentStock"));
        minStockColumn.setCellValueFactory(new PropertyValueFactory<>("minStock"));
        maxStockColumn.setCellValueFactory(new PropertyValueFactory<>("maxStock"));
        statusColumn.setCellValueFactory(cellData -> {
            Product p = cellData.getValue();
            if (p.getCurrentStock() <= 0) return new SimpleStringProperty("RUPTURE");
            if (p.getCurrentStock() <= p.getMinStock()) return new SimpleStringProperty("FAIBLE");
            if (p.getMaxStock() > 0 && p.getCurrentStock() >= p.getMaxStock()) return new SimpleStringProperty("SURSTOCK");
            return new SimpleStringProperty("OK");
        });

        alertsTable.setItems(alertsList);

        // Colorer les lignes selon le statut
        alertsTable.setRowFactory(tv -> new TableRow<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getCurrentStock() <= 0) {
                    setStyle("-fx-background-color: #fee2e2;");
                } else if (item.getCurrentStock() <= item.getMinStock()) {
                    setStyle("-fx-background-color: #fef3c7;");
                } else if (item.getMaxStock() > 0 && item.getCurrentStock() >= item.getMaxStock()) {
                    setStyle("-fx-background-color: #dbeafe;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void setupFilter() {
        filterComboBox.setItems(FXCollections.observableArrayList("Tous", "Rupture", "Stock faible", "Surstock", "OK"));
        filterComboBox.getSelectionModel().selectFirst();
        filterComboBox.setOnAction(e -> filterAlerts());
    }

    private void loadAlerts() {
        try {
            List<Product> products = productService.findAll();
            alertsList.setAll(products.stream()
                .filter(p -> p.getCurrentStock() <= p.getMinStock() || p.getCurrentStock() <= 0 || (p.getMaxStock() > 0 && p.getCurrentStock() >= p.getMaxStock()))
                .toList());
        } catch (Exception e) {
            logger.error("Erreur chargement alertes", e);
            showError("Erreur", "Impossible de charger les alertes");
        }
    }

    private void filterAlerts() {
        String filter = filterComboBox.getValue();
        if (filter == null || "Tous".equals(filter)) {
            loadAlerts();
            return;
        }

        try {
            List<Product> products = productService.findAll();
            List<Product> filtered = products.stream().filter(p -> {
                switch (filter) {
                    case "Rupture": return p.getCurrentStock() <= 0;
                    case "Stock faible": return p.getCurrentStock() > 0 && p.getCurrentStock() <= p.getMinStock();
                    case "Surstock": return p.getMaxStock() > 0 && p.getCurrentStock() >= p.getMaxStock();
                    case "OK": return p.getCurrentStock() > p.getMinStock() && (p.getMaxStock() == 0 || p.getCurrentStock() < p.getMaxStock());
                    default: return true;
                }
            }).toList();
            alertsList.setAll(filtered);
        } catch (Exception e) {
            logger.error("Erreur filtrage alertes", e);
        }
    }

    @FXML
    private void handleRefresh() {
        loadAlerts();
        filterComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleReorder() {
        Product selected = alertsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Réapprovisionnement", "Créer bon de commande pour : " + selected.getName() + " (à implémenter)");
        }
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