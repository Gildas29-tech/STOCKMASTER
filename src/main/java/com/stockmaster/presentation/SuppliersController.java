package com.stockmaster.presentation;

import com.stockmaster.model.Supplier;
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
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des fournisseurs.
 */
public class SuppliersController {

    private static final Logger logger = LoggerFactory.getLogger(SuppliersController.class);

    private final SupplierService supplierService;

    @FXML
    private TableView<Supplier> suppliersTable;

    @FXML
    private TableColumn<Supplier, String> codeColumn;

    @FXML
    private TableColumn<Supplier, String> nameColumn;

    @FXML
    private TableColumn<Supplier, String> contactNameColumn;

    @FXML
    private TableColumn<Supplier, String> emailColumn;

    @FXML
    private TableColumn<Supplier, String> phoneColumn;

    @FXML
    private TableColumn<Supplier, String> cityColumn;

    @FXML
    private TableColumn<Supplier, Boolean> activeColumn;

    @FXML
    private TableColumn<Supplier, BigDecimal> balanceColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button addButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button refreshButton;

    private ObservableList<Supplier> suppliersList = FXCollections.observableArrayList();

    public SuppliersController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadSuppliers();
        setupSelectionListener();
    }

    private void setupTable() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        contactNameColumn.setCellValueFactory(new PropertyValueFactory<>("contactName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balance"));

        suppliersTable.setItems(suppliersList);
    }

    private void loadSuppliers() {
        try {
            List<Supplier> suppliers = supplierService.findAll();
            suppliersList.setAll(suppliers);
        } catch (Exception e) {
            logger.error("Erreur chargement fournisseurs", e);
            showError("Erreur", "Impossible de charger les fournisseurs");
        }
    }

    private void setupSelectionListener() {
        suppliersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });
        editButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        try {
            List<Supplier> suppliers;
            if (query != null && !query.trim().isEmpty()) {
                suppliers = supplierService.search(query);
            } else {
                suppliers = supplierService.findAll();
            }
            suppliersList.setAll(suppliers);
        } catch (Exception e) {
            logger.error("Erreur recherche fournisseurs", e);
        }
    }

    @FXML
    private void handleAdd() {
        showInfo("Info", "Formulaire d'ajout fournisseur - à implémenter");
    }

    @FXML
    private void handleEdit() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showInfo("Info", "Formulaire d'édition fournisseur : " + selected.getName() + " - à implémenter");
        }
    }

    @FXML
    private void handleDelete() {
        Supplier selected = suppliersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Supprimer");
            confirm.setHeaderText("Supprimer le fournisseur");
            confirm.setContentText("Êtes-vous sûr de vouloir supprimer \"" + selected.getName() + "\" ?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        supplierService.delete(selected);
                        loadSuppliers();
                        showInfo("Succès", "Fournisseur supprimé");
                    } catch (Exception e) {
                        logger.error("Erreur suppression fournisseur", e);
                        showError("Erreur", "Impossible de supprimer : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleRefresh() {
        loadSuppliers();
        searchField.clear();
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