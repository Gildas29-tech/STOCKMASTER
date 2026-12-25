package com.stockmaster.presentation;

import com.stockmaster.model.Purchase;
import com.stockmaster.model.PurchaseStatus;
import com.stockmaster.model.Supplier;
import com.stockmaster.service.PurchaseService;
import com.stockmaster.service.SupplierService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Contrôleur pour la liste des approvisionnements.
 */
public class PurchasesController {

    private static final Logger logger = LoggerFactory.getLogger(PurchasesController.class);

    private final PurchaseService purchaseService;

    @FXML
    private TableView<Purchase> purchasesTable;

    @FXML
    private TableColumn<Purchase, String> referenceColumn;

    @FXML
    private TableColumn<Purchase, String> supplierColumn;

    @FXML
    private TableColumn<Purchase, LocalDate> orderDateColumn;

    @FXML
    private TableColumn<Purchase, LocalDate> expectedDateColumn;

    @FXML
    private TableColumn<Purchase, PurchaseStatus> statusColumn;

    @FXML
    private TableColumn<Purchase, BigDecimal> totalAmountColumn;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<PurchaseStatus> statusFilter;

    @FXML
    private ComboBox<Supplier> supplierFilter;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Button newButton;

    @FXML
    private Button editButton;

    @FXML
    private Button receiveButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button refreshButton;

    private ObservableList<Purchase> purchasesList = FXCollections.observableArrayList();

    public PurchasesController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadFilters();
        loadPurchases();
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
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        totalAmountColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        purchasesTable.setItems(purchasesList);
    }

    private void loadFilters() {
        statusFilter.setItems(FXCollections.observableArrayList(PurchaseStatus.values()));
        statusFilter.getItems().add(0, null);
        statusFilter.setCellFactory(c -> new ListCell<>() {
            @Override
            protected void updateItem(PurchaseStatus item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Tous les statuts" : item.name());
            }
        });
        statusFilter.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(PurchaseStatus item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Tous les statuts" : item.name());
            }
        });
        statusFilter.getSelectionModel().selectFirst();

        // Supplier filter would need SupplierService - skipping for now
    }

    private void loadPurchases() {
        try {
            List<Purchase> purchases = purchaseService.findAll();
            purchasesList.setAll(purchases);
        } catch (Exception e) {
            logger.error("Erreur chargement approvisionnements", e);
            showError("Erreur", "Impossible de charger les approvisionnements");
        }
    }

    private void setupSelectionListener() {
        purchasesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            receiveButton.setDisable(!hasSelection || newVal.getStatus() != PurchaseStatus.ORDERED && newVal.getStatus() != PurchaseStatus.PARTIAL);
            cancelButton.setDisable(!hasSelection || newVal.getStatus() == PurchaseStatus.RECEIVED || newVal.getStatus() == PurchaseStatus.CANCELLED);
        });
        editButton.setDisable(true);
        receiveButton.setDisable(true);
        cancelButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        // TODO: Implémenter recherche avec filtres
        loadPurchases();
    }

    @FXML
    private void handleNew() {
        // TODO: Ouvrir formulaire nouveau
        showInfo("Info", "Nouvel approvisionnement - à implémenter");
    }

    @FXML
    private void handleEdit() {
        Purchase selected = purchasesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // TODO: Ouvrir formulaire édition
            showInfo("Info", "Modifier : " + selected.getReference() + " - à implémenter");
        }
    }

    @FXML
    private void handleReceive() {
        Purchase selected = purchasesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // TODO: Ouvrir formulaire réception
            showInfo("Info", "Réception : " + selected.getReference() + " - à implémenter");
        }
    }

    @FXML
    private void handleCancel() {
        Purchase selected = purchasesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Annuler");
            confirm.setHeaderText("Annuler le bon de commande");
            confirm.setContentText("Êtes-vous sûr de vouloir annuler \"" + selected.getReference() + "\" ?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        purchaseService.cancelPurchase(selected.getId());
                        loadPurchases();
                        showInfo("Succès", "Bon de commande annulé");
                    } catch (Exception e) {
                        logger.error("Erreur annulation", e);
                        showError("Erreur", "Impossible d'annuler : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleRefresh() {
        loadPurchases();
        searchField.clear();
        statusFilter.getSelectionModel().selectFirst();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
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