package com.stockmaster.presentation;

import com.stockmaster.model.Category;
import com.stockmaster.service.CategoryService;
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

/**
 * Contrôleur pour la gestion des catégories.
 */
public class CategoriesController {

    private static final Logger logger = LoggerFactory.getLogger(CategoriesController.class);

    private final CategoryService categoryService;

    @FXML
    private TableView<Category> categoriesTable;

    @FXML
    private TableColumn<Category, String> codeColumn;

    @FXML
    private TableColumn<Category, String> nameColumn;

    @FXML
    private TableColumn<Category, String> descriptionColumn;

    @FXML
    private TableColumn<Category, Boolean> activeColumn;

    @FXML
    private TableColumn<Category, Integer> productCountColumn;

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

    private ObservableList<Category> categoriesList = FXCollections.observableArrayList();

    public CategoriesController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadCategories();
        setupSelectionListener();
    }

    private void setupTable() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));
        productCountColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(
                cellData.getValue().getProducts() != null ? cellData.getValue().getProducts().size() : 0
            ))
        );

        categoriesTable.setItems(categoriesList);
    }

    private void loadCategories() {
        try {
            List<Category> categories = categoryService.findAll();
            categoriesList.setAll(categories);
        } catch (Exception e) {
            logger.error("Erreur chargement catégories", e);
            showError("Erreur", "Impossible de charger les catégories");
        }
    }

    private void setupSelectionListener() {
        categoriesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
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
            List<Category> categories;
            if (query != null && !query.trim().isEmpty()) {
                categories = categoryService.search(query);
            } else {
                categories = categoryService.findAll();
            }
            categoriesList.setAll(categories);
        } catch (Exception e) {
            logger.error("Erreur recherche catégories", e);
        }
    }

    @FXML
    private void handleAdd() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Nouvelle catégorie");
        dialog.setHeaderText("Créer une catégorie");
        dialog.setContentText("Nom :");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                try {
                    Category category = new Category();
                    category.setName(name.trim());
                    category.setCode(generateCode(name.trim()));
                    category.setActive(true);
                    categoryService.save(category);
                    loadCategories();
                    showInfo("Succès", "Catégorie créée");
                } catch (Exception e) {
                    logger.error("Erreur création catégorie", e);
                    showError("Erreur", "Impossible de créer : " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleEdit() {
        Category selected = categoriesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            TextInputDialog dialog = new TextInputDialog(selected.getName());
            dialog.setTitle("Modifier catégorie");
            dialog.setHeaderText("Modifier la catégorie");
            dialog.setContentText("Nom :");

            Optional<String> result = dialog.showAndWait();
            result.ifPresent(name -> {
                if (!name.trim().isEmpty()) {
                    try {
                        selected.setName(name.trim());
                        categoryService.save(selected);
                        loadCategories();
                        showInfo("Succès", "Catégorie modifiée");
                    } catch (Exception e) {
                        logger.error("Erreur modification catégorie", e);
                        showError("Erreur", "Impossible de modifier : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleDelete() {
        Category selected = categoriesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Supprimer");
            confirm.setHeaderText("Supprimer la catégorie");
            confirm.setContentText("Êtes-vous sûr de vouloir supprimer \"" + selected.getName() + "\" ?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        categoryService.delete(selected);
                        loadCategories();
                        showInfo("Succès", "Catégorie supprimée");
                    } catch (Exception e) {
                        logger.error("Erreur suppression catégorie", e);
                        showError("Erreur", "Impossible de supprimer : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleRefresh() {
        loadCategories();
        searchField.clear();
    }

    private String generateCode(String name) {
        String base = name.toUpperCase().replaceAll("[^A-Z0-9]", "").substring(0, Math.min(4, name.length()));
        return base + System.currentTimeMillis() % 1000;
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