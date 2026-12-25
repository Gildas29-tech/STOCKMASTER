package com.stockmaster.presentation;

import com.stockmaster.model.Sale;
import com.stockmaster.model.SaleStatus;
import com.stockmaster.service.SaleService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Contrôleur pour la gestion des factures.
 */
public class InvoicesController {

    private static final Logger logger = LoggerFactory.getLogger(InvoicesController.class);

    private final SaleService saleService;

    @FXML
    private TableView<Sale> invoicesTable;

    @FXML
    private TableColumn<Sale, String> invoiceNumberColumn;

    @FXML
    private TableColumn<Sale, String> customerColumn;

    @FXML
    private TableColumn<Sale, LocalDate> invoiceDateColumn;

    @FXML
    private TableColumn<Sale, SaleStatus> statusColumn;

    @FXML
    private TableColumn<Sale, BigDecimal> totalAmountColumn;

    @FXML
    private TableColumn<Sale, BigDecimal> paidAmountColumn;

    @FXML
    private TableColumn<Sale, BigDecimal> balanceColumn;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<SaleStatus> statusFilter;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Button viewButton;

    @FXML
    private Button printButton;

    @FXML
    private Button exportButton;

    @FXML
    private Button paymentButton;

    @FXML
    private Button refreshButton;

    private ObservableList<Sale> invoicesList = FXCollections.observableArrayList();

    public InvoicesController(SaleService saleService) {
        this.saleService = saleService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadFilters();
        loadInvoices();
        setupSelectionListener();
    }

    private void setupTable() {
        invoiceNumberColumn.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
        customerColumn.setCellValueFactory(cellData -> {
            var cust = cellData.getValue().getCustomer();
            return new SimpleStringProperty(cust != null ? cust.getName() : "Client occasionnel");
        });
        invoiceDateColumn.setCellValueFactory(cellData ->
            new SimpleObjectProperty<>(cellData.getValue().getSaleDate().toLocalDate())
        );
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        totalAmountColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        paidAmountColumn.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));
        balanceColumn.setCellValueFactory(cellData -> {
            Sale s = cellData.getValue();
            BigDecimal balance = s.getTotalAmount().subtract(s.getPaidAmount());
            return new SimpleObjectProperty<>(balance);
        });

        invoicesTable.setItems(invoicesList);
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

    private void loadInvoices() {
        try {
            List<Sale> invoices = saleService.findAll();
            invoicesList.setAll(invoices);
        } catch (Exception e) {
            logger.error("Erreur chargement factures", e);
            showError("Erreur", "Impossible de charger les factures");
        }
    }

    private void setupSelectionListener() {
        invoicesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            boolean hasSelection = newVal != null;
            viewButton.setDisable(!hasSelection);
            printButton.setDisable(!hasSelection);
            exportButton.setDisable(!hasSelection);
            paymentButton.setDisable(!hasSelection || newVal.getStatus() != SaleStatus.COMPLETED);
        });
        viewButton.setDisable(true);
        printButton.setDisable(true);
        exportButton.setDisable(true);
        paymentButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        loadInvoices();
    }

    @FXML
    private void handleView() {
        Sale selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Détails facture", "Voir : " + selected.getInvoiceNumber() + " - à implémenter");
        }
    }

    @FXML
    private void handlePrint() {
        Sale selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Imprimer", "Imprimer facture : " + selected.getInvoiceNumber() + " - à implémenter (JasperReports)");
        }
    }

    @FXML
    private void handleExport() {
        Sale selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Exporter facture");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF", "*.pdf"),
                new FileChooser.ExtensionFilter("Excel", "*.xlsx")
            );
            fileChooser.setInitialFileName(selected.getInvoiceNumber() + ".pdf");
            File file = fileChooser.showSaveDialog(exportButton.getScene().getWindow());
            if (file != null) {
                showInfo("Exporter", "Export vers " + file.getName() + " - à implémenter");
            }
        }
    }

    @FXML
    private void handlePayment() {
        Sale selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Paiement", "Enregistrer paiement pour : " + selected.getInvoiceNumber() + " - à implémenter");
        }
    }

    @FXML
    private void handleRefresh() {
        loadInvoices();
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