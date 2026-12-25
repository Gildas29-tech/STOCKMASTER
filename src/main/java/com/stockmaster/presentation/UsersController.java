package com.stockmaster.presentation;

import com.stockmaster.model.Role;
import com.stockmaster.model.User;
import com.stockmaster.service.RoleService;
import com.stockmaster.service.UserService;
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
 * Contrôleur pour la gestion des utilisateurs.
 */
public class UsersController {

    private static final Logger logger = LoggerFactory.getLogger(UsersController.class);

    private final UserService userService;
    private final RoleService roleService;

    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> fullNameColumn;

    @FXML
    private TableColumn<User, String> emailColumn;

    @FXML
    private TableColumn<User, String> rolesColumn;

    @FXML
    private TableColumn<User, Boolean> activeColumn;

    @FXML
    private TableColumn<User, java.time.LocalDateTime> lastLoginColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button addButton;

    @FXML
    private Button editButton;

    @FXML
    private Button resetPasswordButton;

    @FXML
    private Button toggleActiveButton;

    @FXML
    private Button refreshButton;

    private ObservableList<User> usersList = FXCollections.observableArrayList();

    public UsersController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadUsers();
        setupSelectionListener();
    }

    private void setupTable() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        rolesColumn.setCellValueFactory(cellData -> {
            User user = cellData.getValue();
            String roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.joining(", "));
            return new SimpleStringProperty(roles);
        });
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));
        lastLoginColumn.setCellValueFactory(new PropertyValueFactory<>("lastLogin"));

        usersTable.setItems(usersList);
    }

    private void loadUsers() {
        try {
            List<User> users = userService.findAll();
            usersList.setAll(users);
        } catch (Exception e) {
            logger.error("Erreur chargement utilisateurs", e);
            showError("Erreur", "Impossible de charger les utilisateurs");
        }
    }

    private void setupSelectionListener() {
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            resetPasswordButton.setDisable(!hasSelection);
            toggleActiveButton.setDisable(!hasSelection);
        });
        editButton.setDisable(true);
        resetPasswordButton.setDisable(true);
        toggleActiveButton.setDisable(true);
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText();
        try {
            List<User> users;
            if (query != null && !query.trim().isEmpty()) {
                users = userService.searchUsers(query);
            } else {
                users = userService.findAll();
            }
            usersList.setAll(users);
        } catch (Exception e) {
            logger.error("Erreur recherche utilisateurs", e);
        }
    }

    @FXML
    private void handleAdd() {
        // TODO: Ouvrir formulaire d'ajout
        showInfo("Info", "Formulaire d'ajout utilisateur - à implémenter");
    }

    @FXML
    private void handleEdit() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // TODO: Ouvrir formulaire d'édition
            showInfo("Info", "Formulaire d'édition utilisateur : " + selected.getUsername() + " - à implémenter");
        }
    }

    @FXML
    private void handleResetPassword() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Réinitialiser mot de passe");
            dialog.setHeaderText("Nouveau mot de passe pour " + selected.getUsername());
            dialog.setContentText("Mot de passe :");

            Optional<String> result = dialog.showAndWait();
            result.ifPresent(password -> {
                if (!password.trim().isEmpty()) {
                    try {
                        userService.resetPassword(selected, password.trim());
                        showInfo("Succès", "Mot de passe réinitialisé");
                    } catch (Exception e) {
                        logger.error("Erreur réinitialisation mot de passe", e);
                        showError("Erreur", "Impossible de réinitialiser : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleToggleActive() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                if (selected.isActive()) {
                    userService.deactivateUser(selected);
                    showInfo("Succès", "Utilisateur désactivé");
                } else {
                    userService.activateUser(selected);
                    showInfo("Succès", "Utilisateur activé");
                }
                loadUsers();
            } catch (Exception e) {
                logger.error("Erreur changement statut", e);
                showError("Erreur", "Impossible de changer le statut : " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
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