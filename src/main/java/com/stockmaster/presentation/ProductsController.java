package com.stockmaster.presentation;

import com.stockmaster.model.Category;
import com.stockmaster.model.Product;
import com.stockmaster.model.Supplier;
import com.stockmaster.service.CategoryService;
import com.stockmaster.service.ProductService;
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
 * Contrôleur pour la gestion des produits.
 */
public class ProductsController {

    private static final Logger logger = LoggerFactory.getLogger(ProductsController.class);

    private final ProductService productService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;

    @FXML
    private TableView<Product> productsTable;

    @FXML
    private TableColumn<Product, String> codeColumn;

    @FXML
    private TableColumn<Product, String> nameColumn;

    @FXML
    private TableColumn<Product, String> categoryColumn;

    @FXML
    private TableColumn<Product, String> supplierColumn;

    @FXML
    private TableColumn<Product, BigDecimal> purchasePriceColumn;

    @FXML
    private TableColumn<Product, BigDecimal> salePriceColumn;

    @FXML
    private TableColumn<Product, Integer> stockColumn;

    @FXML
    private TableColumn<Product, Integer> minStockColumn;

    @FXML
    private TableColumn<Product, Boolean> activeColumn;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<Category> categoryFilter;

    @FXML
    private ComboBox<Supplier> supplierFilter;

    @FXML
    private Button addButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button refreshButton;

    private ObservableList<Product> productsList = FXCollections.observableArrayList();

    public ProductsController(ProductService productService, CategoryService categoryService, SupplierService supplierService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadFilters();
        loadProducts();
        setupSelectionListener();
    }

    private void setupTable() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(cellData -> {
            Category cat = cellData.getValue().getCategory();
            return new SimpleStringProperty(cat != null ? cat.getName() : "");
        });
        supplierColumn.setCellValueFactory(cellData -> {
            Supplier sup = cellData.getValue().getSupplier();
            return new SimpleStringProperty(sup != null ? sup.getName() : "");
        });
        purchasePriceColumn.setCellValueFactory(new PropertyValueFactory<>("purchasePrice"));
        salePriceColumn.setCellValueFactory(new PropertyValueFactory<>("salePrice"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("currentStock"));
        minStockColumn.setCellValueFactory(new PropertyValueFactory<>("minStock"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));

        productsTable.setItems(productsList);
    }

    private void loadFilters() {
        List<Category> categories = categoryService.findAll();
        categories.add(0, null); // Option "Toutes"
        categoryFilter.setItems(FXCollections.observableArrayList(categories));
        categoryFilter.setCellFactory(c -> new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Toutes les catégories" : item.getName());
            }
        });
        categoryFilter.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Toutes les catégories" : item.getName());
            }
        });
        categoryFilter.getSelectionModel().selectFirst();

        List<Supplier> suppliers = supplierService.findAll();
        suppliers.add(0, null);
        supplierFilter.setItems(FXCollections.observableArrayList(suppliers));
        supplierFilter.setCellFactory(c -> new ListCell<>() {
            @Override
            protected void updateItem(Supplier item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Tous les fournisseurs" : item.getName());
            }
        });
        supplierFilter.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Supplier item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Tous les fournisseurs" : item.getName());
            }
        });
        supplierFilter.getSelectionModel().selectFirst();
    }

    private void loadProducts() {
        try {
            List<Product> products = productService.findAll();
            productsList.setAll(products);
        } catch (Exception e) {
            logger.error("Erreur chargement produits", e);
            showError("Erreur", "Impossible de charger les produits");
        }
    }

    private void setupSelectionListener() {
        productsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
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
        Category category = categoryFilter.getValue();
        Supplier supplier = supplierFilter.getValue();

        try {
            List<Product> products;
            if (query != null && !query.trim().isEmpty()) {
                products = productService.search(query);
            } else if (category != null) {
                products = productService.findByCategory(category);
            } else if (supplier != null) {
                products = productService.findBySupplier(supplier);
            } else {
                products = productService.findAll();
            }
            productsList.setAll(products);
        } catch (Exception e) {
            logger.error("Erreur recherche produits", e);
        }
    }

    @FXML
    private void handleAdd() {
        // TODO: Ouvrir formulaire d'ajout
        showInfo("Info", "Formulaire d'ajout à implémenter");
    }

    @FXML
    private void handleEdit() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // TODO: Ouvrir formulaire d'édition
            showInfo("Info", "Formulaire d'édition à implémenter pour : " + selected.getName());
        }
    }

    @FXML
    private void handleDelete() {
        Product selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Supprimer");
            confirm.setHeaderText("Supprimer le produit");
            confirm.setContentText("Êtes-vous sûr de vouloir supprimer \"" + selected.getName() + "\" ?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        productService.delete(selected);
                        loadProducts();
                        showInfo("Succès", "Produit supprimé");
                    } catch (Exception e) {
                        logger.error("Erreur suppression produit", e);
                        showError("Erreur", "Impossible de supprimer : " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleRefresh() {
        loadProducts();
        searchField.clear();
        categoryFilter.getSelectionModel().selectFirst();
        supplierFilter.getSelectionModel().selectFirst();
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