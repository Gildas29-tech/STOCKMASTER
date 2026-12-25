package com.stockmaster.presentation;

import com.stockmaster.model.Permission;
import com.stockmaster.model.Role;
import com.stockmaster.service.RoleService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Contrôleur pour la gestion des rôles et permissions.
 */
public class RolesController {

    private static final Logger logger = LoggerFactory.getLogger(RolesController.class);

    private final RoleService roleService;

    @FXML
    private TableView<Role> rolesTable;

    @FXML
    private TableColumn<Role, String> nameColumn;

    @FXML
    private TableColumn<Role, String> descriptionColumn;

    @FXML
    private TableColumn<Role, String> permissionsColumn;

    @FXML
    private Button addButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button refreshButton;

    private ObservableList<Role> rolesList = FXCollections.observableArrayList();

    public RolesController(RoleService roleService) {
        this.roleService = roleService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadRoles();
        setupSelectionListener();
    }

    private void setupTable() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        permissionsColumn.setCellValueFactory(cellData -> {
            Role role = cellData.getValue();
            String perms = role.getPermissions().stream()
                .map(Permission::getName)
                .collect(Collectors.joining(", "));
            return new SimpleStringProperty(perms);
        });

        rolesTable.setItems(rolesList);
    }

    private void loadRoles() {
        try {
            List<Role> roles = roleService.findAll();
            rolesList.setAll(roles);
        } catch (Exception e) {
            logger.error("Erreur chargement rôles", e);
            showError("Erreur", "Impossible de charger les rôles");
        }
    }

    private void setupSelectionListener() {
        rolesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });
        editButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    @FXML
    private void handleAdd() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouveau rôle");
        dialog.setHeaderText("Créer un rôle");
        dialog.setContentText("Nom du rôle :");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                try {
                    Role role = new Role();
                    role.setName(name.trim().toUpperCase());
                    role.setDescription("Rôle personnalisé");
                    roleService.save(role);
                    loadRoles();
                    showInfo("Succès", "Rôle créé");
                } catch (Exception e) {
                    logger.error("Erreur création rôle", e);
                    showError("Erreur", "Impossible de créer : " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleEdit() {
        Role selected = rolesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // TODO: Ouvrir formulaire d'édition avec gestion des permissions
            showInfo("Info", "Formulaire d'édition rôle : " + selected.getName() + " - à implémenter (avec gestion permissions)");
        }
    }

    @FXML
    private void handleDelete() {
        Role selected = rolesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Supprimer");
            confirm.setHeaderText("Supprimer le rôle");
            confirm.setContentText("Êtes-vous sûr de vouloir supprimer \"" + selected.getName() + "\" ?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        roleService.delete(selected);
                        loadRoles();
                        showInfo("Succès", "Rôle supprimé");
                    } catch (Exception e) {
                        logger.error("Erreur suppression rôle", e);
                        showError("Erreur", "Impossible de supprimer : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleRefresh() {
        loadRoles();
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