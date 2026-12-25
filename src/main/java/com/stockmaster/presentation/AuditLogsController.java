package com.stockmaster.presentation;

import com.stockmaster.model.AuditAction;
import com.stockmaster.model.AuditLog;
import com.stockmaster.model.BaseEntity;
import com.stockmaster.repository.AuditLogRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur pour la consultation des journaux d'audit.
 */
public class AuditLogsController {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogsController.class);

    private final AuditLogRepository auditLogRepository;

    @FXML
    private TableView<AuditLog> auditTable;

    @FXML
    private TableColumn<AuditLog, LocalDateTime> timestampColumn;

    @FXML
    private TableColumn<AuditLog, String> usernameColumn;

    @FXML
    private TableColumn<AuditLog, AuditAction> actionColumn;

    @FXML
    private TableColumn<AuditLog, String> entityColumn;

    @FXML
    private TableColumn<AuditLog, String> entityIdColumn;

    @FXML
    private TableColumn<AuditLog, String> detailsColumn;

    @FXML
    private TableColumn<AuditLog, String> ipAddressColumn;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<AuditAction> actionFilter;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Button refreshButton;

    @FXML
    private Button exportButton;

    private ObservableList<AuditLog> auditList = FXCollections.observableArrayList();

    public AuditLogsController(SessionFactory sessionFactory) {
        this.auditLogRepository = new AuditLogRepository(sessionFactory);
    }

    @FXML
    public void initialize() {
        setupTable();
        loadFilters();
        loadAuditLogs();
    }

    private void setupTable() {
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        actionColumn.setCellValueFactory(new PropertyValueFactory<>("action"));
        entityColumn.setCellValueFactory(new PropertyValueFactory<>("entityName"));
        entityIdColumn.setCellValueFactory(new PropertyValueFactory<>("entityId"));
        detailsColumn.setCellValueFactory(new PropertyValueFactory<>("details"));
        ipAddressColumn.setCellValueFactory(new PropertyValueFactory<>("ipAddress"));

        auditTable.setItems(auditList);
    }

    private void loadFilters() {
        actionFilter.setItems(FXCollections.observableArrayList(AuditAction.values()));
        actionFilter.getItems().add(0, null);
        actionFilter.setCellFactory(c -> new ListCell<>() {
            @Override
            protected void updateItem(AuditAction item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Toutes les actions" : item.name());
            }
        });
        actionFilter.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(AuditAction item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Toutes les actions" : item.name());
            }
        });
        actionFilter.getSelectionModel().selectFirst();
    }

    private void loadAuditLogs() {
        try {
            List<AuditLog> logs = auditLogRepository.findAll();
            auditList.setAll(logs);
        } catch (Exception e) {
            logger.error("Erreur chargement journaux d'audit", e);
            showError("Erreur", "Impossible de charger les journaux d'audit");
        }
    }

    @FXML
    private void handleSearch() {
        // TODO: Implémenter recherche avec filtres
        loadAuditLogs();
    }

    @FXML
    private void handleRefresh() {
        loadAuditLogs();
        searchField.clear();
        actionFilter.getSelectionModel().selectFirst();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
    }

    @FXML
    private void handleExport() {
        showInfo("Export", "Export des journaux d'audit - à implémenter");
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