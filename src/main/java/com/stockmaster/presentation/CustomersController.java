package com.stockmaster.presentation;

import com.stockmaster.model.Customer;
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
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des clients.
 */
public class CustomersController {

    private static final Logger logger = LoggerFactory.getLogger(CustomersController.class);

    private final CustomerService customerService;

    @FXML
    private TableView<Customer> customersTable;

    @FXML
    private TableColumn<Customer, String> codeColumn;

    @FXML
    private TableColumn<Customer, String> nameColumn;

    @FXML
    private TableColumn<Customer, String> emailColumn;

    @FXML
    private TableColumn<Customer, String> phoneColumn;

    @FXML
    private TableColumn<Customer, String> cityColumn;

    @FXML
    private TableColumn<Customer, Boolean> activeColumn;

    @FXML
    private TableColumn<Customer, BigDecimal> balanceColumn;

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

    private ObservableList<Customer> customersList = FXCollections.observableArrayList();

    public CustomersController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadCustomers();
        setupSelectionListener();
    }

    private void setupTable() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balance"));

        customersTable.setItems(customersList);
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerService.findAll();
            customersList.setAll(customers);
        } catch (Exception e) {
            logger.error("Erreur chargement clients", e);
            showError("Erreur", "Impossible de charger les clients");
        }
    }

    private void setupSelectionListener() {
        customersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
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
            List<Customer> customers;
            if (query != null && !query.trim().isEmpty()) {
                customers = customerService.search(query);
            } else {
                customers = customerService.findAll();
            }
            customersList.setAll(customers);
        } catch (Exception e) {
            logger.error("Erreur recherche clients", e);
        }
    }

    @FXML
    private void handleAdd() {
        // TODO: Ouvrir formulaire d'ajout
        showInfo("Info", "Formulaire d'ajout client - à implémenter");
    }

    @FXML
    private void handleEdit() {
        Customer selected = customersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // TODO: Ouvrir formulaire d'édition
            showInfo("Info", "Formulaire d'édition client : " + selected.getName() + " - à implémenter");
        }
    }

    @FXML
    private void handleDelete() {
        Customer selected = customersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Supprimer");
            confirm.setHeaderText("Supprimer le client");
            confirm.setContentText("Êtes-vous sûr de vouloir supprimer \"" + selected.getName() + "\" ?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        customerService.delete(selected);
                        loadCustomers();
                        showInfo("Succès", "Client supprimé");
                    } catch (Exception e) {
                        logger.error("Erreur suppression client", e);
                        showError("Erreur", "Impossible de supprimer : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleRefresh() {
        loadCustomers();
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