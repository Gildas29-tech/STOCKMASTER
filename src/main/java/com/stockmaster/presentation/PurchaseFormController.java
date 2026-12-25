package com.stockmaster.presentation;

import com.stockmaster.model.Product;
import com.stockmaster.model.Purchase;
import com.stockmaster.model.PurchaseItem;
import com.stockmaster.model.PurchaseStatus;
import com.stockmaster.model.Supplier;
import com.stockmaster.service.ProductService;
import com.stockmaster.service.PurchaseService;
import com.stockmaster.service.SupplierService;
import javafx.beans.property.SimpleObjectProperty;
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
import java.util.Optional;

/**
 * Contrôleur pour le formulaire d'approvisionnement.
 */
public class PurchaseFormController {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseFormController.class);

    private final PurchaseService purchaseService;
    private final SupplierService supplierService;
    private final ProductService productService;
    private final Purchase existingPurchase;

    @FXML
    private TextField referenceField;

    @FXML
    private ComboBox<Supplier> supplierComboBox;

    @FXML
    private DatePicker orderDatePicker;

    @FXML
    private DatePicker expectedDatePicker;

    @FXML
    private TextArea notesArea;

    @FXML
    private TableView<PurchaseItem> itemsTable;

    @FXML
    private TableColumn<PurchaseItem, String> productCodeColumn;

    @FXML
    private TableColumn<PurchaseItem, String> productNameColumn;

    @FXML
    private TableColumn<PurchaseItem, Integer> quantityColumn;

    @FXML
    private TableColumn<PurchaseItem, BigDecimal> unitPriceColumn;

    @FXML
    private TableColumn<PurchaseItem, BigDecimal> totalPriceColumn;

    @FXML
    private ComboBox<Product> productComboBox;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField unitPriceField;

    @FXML
    private Button addItemButton;

    @FXML
    private Button removeItemButton;

    @FXML
    private Label totalAmountLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private ObservableList<PurchaseItem> itemsList = FXCollections.observableArrayList();
    private Purchase currentPurchase;

    public PurchaseFormController(PurchaseService purchaseService, SupplierService supplierService, ProductService productService, Purchase existingPurchase) {
        this.purchaseService = purchaseService;
        this.supplierService = supplierService;
        this.productService = productService;
        this.existingPurchase = existingPurchase;
    }

    @FXML
    public void initialize() {
        setupItemTable();
        loadSuppliers();
        loadProducts();
        initializeForm();
    }

    private void setupItemTable() {
        productCodeColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getProduct() != null ? cellData.getValue().getProduct().getCode() : "")
        );
        productNameColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getProduct() != null ? cellData.getValue().getProduct().getName() : "")
        );
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        unitPriceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        totalPriceColumn.setCellValueFactory(cellData ->
            new SimpleObjectProperty<>(cellData.getValue().getTotalPrice())
        );

        itemsTable.setItems(itemsList);
        updateTotalAmount();

        itemsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            removeItemButton.setDisable(newVal == null);
        });
        removeItemButton.setDisable(true);
    }

    private void loadSuppliers() {
        try {
            List<Supplier> suppliers = supplierService.findActiveSuppliers();
            supplierComboBox.setItems(FXCollections.observableArrayList(suppliers));
            supplierComboBox.setCellFactory(c -> new ListCell<>() {
                @Override
                protected void updateItem(Supplier item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getName());
                }
            });
            supplierComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Supplier item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getName());
                }
            });
        } catch (Exception e) {
            logger.error("Erreur chargement fournisseurs", e);
        }
    }

    private void loadProducts() {
        try {
            List<Product> products = productService.findAll();
            productComboBox.setItems(FXCollections.observableArrayList(products));
            productComboBox.setCellFactory(c -> new ListCell<>() {
                @Override
                protected void updateItem(Product item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getCode() + " - " + item.getName());
                }
            });
            productComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Product item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getCode() + " - " + item.getName());
                }
            });
        } catch (Exception e) {
            logger.error("Erreur chargement produits", e);
        }
    }

    private void initializeForm() {
        if (existingPurchase != null) {
            // Mode édition
            currentPurchase = existingPurchase;
            referenceField.setText(currentPurchase.getReference());
            supplierComboBox.getSelectionModel().select(currentPurchase.getSupplier());
            orderDatePicker.setValue(currentPurchase.getOrderDate());
            expectedDatePicker.setValue(currentPurchase.getExpectedDate());
            notesArea.setText(currentPurchase.getNotes());

            itemsList.setAll(currentPurchase.getItems());
            updateTotalAmount();
        } else {
            // Mode création
            currentPurchase = new Purchase();
            referenceField.setText(purchaseService.generateNextReference());
            orderDatePicker.setValue(LocalDate.now());
            expectedDatePicker.setValue(LocalDate.now().plusDays(7));
        }
    }

    @FXML
    private void handleAddItem() {
        Product product = productComboBox.getValue();
        String qtyText = quantityField.getText();
        String priceText = unitPriceField.getText();

        if (product == null) {
            showError("Erreur", "Sélectionnez un produit");
            return;
        }

        int quantity;
        BigDecimal unitPrice;
        try {
            quantity = Integer.parseInt(qtyText);
            unitPrice = new BigDecimal(priceText);
        } catch (NumberFormatException e) {
            showError("Erreur", "Quantité et prix unitaire doivent être des nombres valides");
            return;
        }

        if (quantity <= 0) {
            showError("Erreur", "La quantité doit être positive");
            return;
        }

        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            showError("Erreur", "Le prix unitaire ne peut pas être négatif");
            return;
        }

        // Vérifier si le produit existe déjà dans la liste
        Optional<PurchaseItem> existing = itemsList.stream()
            .filter(item -> item.getProduct().getId().equals(product.getId()))
            .findFirst();

        if (existing.isPresent()) {
            PurchaseItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            item.setUnitPrice(unitPrice);
            itemsTable.refresh();
        } else {
            PurchaseItem newItem = new PurchaseItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setUnitPrice(unitPrice);
            newItem.setPurchase(currentPurchase);
            itemsList.add(newItem);
        }

        quantityField.clear();
        unitPriceField.clear();
        productComboBox.getSelectionModel().clearSelection();
        updateTotalAmount();
    }

    @FXML
    private void handleRemoveItem() {
        PurchaseItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            itemsList.remove(selected);
            updateTotalAmount();
        }
    }

    private void updateTotalAmount() {
        BigDecimal total = itemsList.stream()
            .map(PurchaseItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalAmountLabel.setText(String.format("Total : %,.2f €", total).replace(",", " ").replace(".", ","));
    }

    @FXML
    private void handleSave() {
        if (supplierComboBox.getValue() == null) {
            showError("Erreur", "Sélectionnez un fournisseur");
            return;
        }

        if (itemsList.isEmpty()) {
            showError("Erreur", "Ajoutez au moins un article");
            return;
        }

        try {
            currentPurchase.setReference(referenceField.getText());
            currentPurchase.setSupplier(supplierComboBox.getValue());
            currentPurchase.setOrderDate(orderDatePicker.getValue());
            currentPurchase.setExpectedDate(expectedDatePicker.getValue());
            currentPurchase.setNotes(notesArea.getText());
            currentPurchase.setItems(itemsList);

            // Recalculer les totaux
            BigDecimal total = itemsList.stream()
                .map(PurchaseItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            currentPurchase.setTotalAmount(total);

            if (existingPurchase == null) {
                currentPurchase.setStatus(PurchaseStatus.ORDERED);
                purchaseService.createPurchase(currentPurchase);
                showInfo("Succès", "Bon de commande créé : " + currentPurchase.getReference());
            } else {
                purchaseService.updatePurchase(currentPurchase);
                showInfo("Succès", "Bon de commande modifié");
            }

            closeWindow();
        } catch (Exception e) {
            logger.error("Erreur sauvegarde achat", e);
            showError("Erreur", "Impossible de sauvegarder : " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((javafx.stage.Window) saveButton.getScene().getWindow()).hide();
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