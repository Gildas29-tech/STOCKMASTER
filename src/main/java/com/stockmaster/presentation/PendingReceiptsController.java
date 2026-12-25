package com.stockmaster.presentation;

import com.stockmaster.model.Purchase;
import com.stockmaster.model.PurchaseItem;
import com.stockmaster.model.PurchaseStatus;
import com.stockmaster.service.PurchaseService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Contrôleur pour les réceptions en attente.
 */
public class PendingReceiptsController {

    private static final Logger logger = LoggerFactory.getLogger(PendingReceiptsController.class);

    private final PurchaseService purchaseService;

    @FXML
    private TableView<Purchase> pendingTable;

    @FXML
    private TableColumn<Purchase, String> referenceColumn;

    @FXML
    private TableColumn<Purchase, String> supplierColumn;

    @FXML
    private TableColumn<Purchase, java.time.LocalDate> orderDateColumn;

    @FXML
    private TableColumn<Purchase, java.time.LocalDate> expectedDateColumn;

    @FXML
    private TableColumn<Purchase, Integer> itemsCountColumn;

    @FXML
    private Button receiveButton;

    @FXML
    private Button refreshButton;

    private ObservableList<Purchase> pendingList = FXCollections.observableArrayList();

    public PendingReceiptsController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadPendingReceipts();
        setupSelectionListener();
    }

    private void setupTable() {
        referenceColumn.setCellValueFactory(new PropertyValueFactory<>("reference"));
        supplierColumn.setCellValueFactory(cellData -> {
            var sup = cellData.getValue().getSupplier();
            return new SimpleStringProperty(sup != null ? sup.getName() : "");
        });
        orderDateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        expectedDateColumn.setCellValueFactory(new PropertyValueFactory<>("expectedDate"));
        itemsCountColumn.setCellValueFactory(cellData ->
            new SimpleObjectProperty<>(cellData.getValue().getItems() != null ? cellData.getValue().getItems().size() : 0)
        );

        pendingTable.setItems(pendingList);
    }

    private void loadPendingReceipts() {
        try {
            List<Purchase> pending = purchaseService.findByStatus(PurchaseStatus.ORDERED);
            pending.addAll(purchaseService.findByStatus(PurchaseStatus.PARTIAL));
            pendingList.setAll(pending);
        } catch (Exception e) {
            logger.error("Erreur chargement réceptions en attente", e);
            showError("Erreur", "Impossible de charger les réceptions en attente");
        }
    }

    private void setupSelectionListener() {
        pendingTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            receiveButton.setDisable(newVal == null);
        });
        receiveButton.setDisable(true);
    }

    @FXML
    private void handleReceive() {
        Purchase selected = pendingTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // TODO: Ouvrir formulaire de réception détaillée
            showInfo("Réception", "Ouvrir formulaire de réception pour : " + selected.getReference() + " - à implémenter");
        }
    }

    @FXML
    private void handleRefresh() {
        loadPendingReceipts();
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