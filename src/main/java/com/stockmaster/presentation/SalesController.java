package com.stockmaster.presentation;

import com.stockmaster.model.Customer;
import com.stockmaster.model.Sale;
import com.stockmaster.model.SaleStatus;
import com.stockmaster.service.SaleService;
import com.stockmaster.service.CustomerService;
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
 * Contrôleur pour la liste des ventes.
 */
public class SalesController {

    private static final Logger logger = LoggerFactory.getLogger(SalesController.class);

    private final SaleService saleService;

    @FXML
    private TableView<Sale> salesTable;

    @FXML
    private TableColumn<Sale, String> invoiceNumberColumn;

    @FXML
    private TableColumn<Sale, String> customerColumn;

    @FXML
    private TableColumn<Sale, LocalDate> saleDateColumn;

    @FXML
    private TableColumn<Sale, SaleStatus> statusColumn;

    @FXML
    private TableColumn<Sale, BigDecimal> totalAmountColumn;

    @FXML
    private TableColumn<Sale, BigDecimal> paidAmountColumn;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<SaleStatus> statusFilter;

    @FXML
    private ComboBox<Customer> customerFilter;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Button newButton;

    @FXML
    private Button editButton;

    @FXML
    private Button viewButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button refreshButton;

    private ObservableList<Sale> salesList = FXCollections.observableArrayList();

    public SalesController(SaleService saleService) {
        this.saleService = saleService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadFilters();
        loadSales();
        setupSelectionListener();
    }

    private void setupTable() {
        invoiceNumberColumn.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
        customerColumn.setCellValueFactory(cellData -> {
            var cust = cellData.getValue().getCustomer();
            return new SimpleStringProperty(cust != null ? cust.getName() : "Client occasionnel");
        });
        saleDateColumn.setCellValueFactory(cellData ->
            new SimpleObjectProperty<>(cellData.getValue().getSaleDate().toLocalDate())
        );
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        totalAmountColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        paidAmountColumn.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));

        salesTable.setItems(salesList);
    }

    private void loadFilters() {
        statusFilter.setItems(FXCollections.observableArrayList(SaleStatus.values()));
        statusFilter.getItems().add(0, null);
        statusFilter.setCellFactory(c -> new ListCell<>() {
            @Override
            protected void updateItem(SaleStatus item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Tous les statuts" : item.name());
            }
        });
        statusFilter.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(SaleStatus item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Tous les statuts" : item.name());
            }
        });
        statusFilter.getSelectionModel().selectFirst();
    }

    private void loadSales() {
        try {
            List<Sale> sales = saleService.findAll();
            salesList.setAll(sales);
        } catch (Exception e) {
            logger.error("Erreur chargement ventes", e);
            showError("Erreur", "Impossible de charger les ventes");
        }
    }

    private void setupSelectionListener() {
        salesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection || newVal.getStatus() == SaleStatus.COMPLETED);
            viewButton.setDisable(!hasSelection);
            cancelButton.setDisable(!hasSelection || newVal.getStatus() == SaleStatus.CANCELLED);
        });
        editButton.setDisable(true);
        viewButton.setDisable(true);
        cancelButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        loadSales();
    }

    @FXML
    private void handleNew() {
        showInfo("Info", "Nouvelle vente - à implémenter");
    }

    @FXML
    private void handleEdit() {
        Sale selected = salesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Info", "Modifier : " + selected.getInvoiceNumber() + " - à implémenter");
        }
    }

    @FXML
    private void handleView() {
        Sale selected = salesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Détails", "Voir : " + selected.getInvoiceNumber() + " - à implémenter");
        }
    }

    @FXML
    private void handleCancel() {
        Sale selected = salesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Annuler");
            confirm.setHeaderText("Annuler la vente");
            confirm.setContentText("Êtes-vous sûr de vouloir annuler \"" + selected.getInvoiceNumber() + "\" ?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        saleService.cancelSale(selected.getId());
                        loadSales();
                        showInfo("Succès", "Vente annulée");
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
        loadSales();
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