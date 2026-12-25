package com.stockmaster.presentation;

import com.stockmaster.model.Customer;
import com.stockmaster.model.Product;
import com.stockmaster.model.Sale;
import com.stockmaster.model.SaleItem;
import com.stockmaster.model.SaleStatus;
import com.stockmaster.service.CustomerService;
import com.stockmaster.service.ProductService;
import com.stockmaster.service.SaleService;
import com.stockmaster.service.PaymentService;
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
 * Contrôleur pour le formulaire de vente (POS).
 */
public class SaleFormController {

    private static final Logger logger = LoggerFactory.getLogger(SaleFormController.class);

    private final SaleService saleService;
    private final ProductService productService;
    private final CustomerService customerService;
    private final PaymentService paymentService;
    private final Sale existingSale;

    @FXML
    private TextField invoiceNumberField;

    @FXML
    private ComboBox<Customer> customerComboBox;

    @FXML
    private DatePicker saleDatePicker;

    @FXML
    private TextArea notesArea;

    @FXML
    private TableView<SaleItem> itemsTable;

    @FXML
    private TableColumn<SaleItem, String> productCodeColumn;

    @FXML
    private TableColumn<SaleItem, String> productNameColumn;

    @FXML
    private TableColumn<SaleItem, Integer> quantityColumn;

    @FXML
    private TableColumn<SaleItem, BigDecimal> unitPriceColumn;

    @FXML
    private TableColumn<SaleItem, BigDecimal> discountColumn;

    @FXML
    private TableColumn<SaleItem, BigDecimal> totalPriceColumn;

    @FXML
    private ComboBox<Product> productComboBox;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField unitPriceField;

    @FXML
    private TextField discountField;

    @FXML
    private Button addItemButton;

    @FXML
    private Button removeItemButton;

    @FXML
    private Label subtotalLabel;

    @FXML
    private Label totalDiscountLabel;

    @FXML
    private Label taxLabel;

    @FXML
    private Label totalAmountLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button completeButton;

    @FXML
    private Button cancelButton;

    private ObservableList<SaleItem> itemsList = FXCollections.observableArrayList();
    private Sale currentSale;

    public SaleFormController(SaleService saleService, ProductService productService, CustomerService customerService, PaymentService paymentService, Sale existingSale) {
        this.saleService = saleService;
        this.productService = productService;
        this.customerService = customerService;
        this.paymentService = paymentService;
        this.existingSale = existingSale;
    }

    @FXML
    public void initialize() {
        setupItemTable();
        loadCustomers();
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
        discountColumn.setCellValueFactory(new PropertyValueFactory<>("discountAmount"));
        totalPriceColumn.setCellValueFactory(cellData ->
            new SimpleObjectProperty<>(cellData.getValue().getTotalPrice())
        );

        itemsTable.setItems(itemsList);
        updateTotals();

        itemsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            removeItemButton.setDisable(newVal == null);
        });
        removeItemButton.setDisable(true);
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerService.findAll();
            customers.add(0, null); // Client occasionnel
            customerComboBox.setItems(FXCollections.observableArrayList(customers));
            customerComboBox.setCellFactory(c -> new ListCell<>() {
                @Override
                protected void updateItem(Customer item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "Client occasionnel" : item.getName());
                }
            });
            customerComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Customer item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "Client occasionnel" : item.getName());
                }
            });
            customerComboBox.getSelectionModel().selectFirst();
        } catch (Exception e) {
            logger.error("Erreur chargement clients", e);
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
                    setText(empty || item == null ? "" : item.getCode() + " - " + item.getName() + " (" + item.getSalePrice() + " €)");
                }
            });
            productComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Product item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getCode() + " - " + item.getName() + " (" + item.getSalePrice() + " €)");
                }
            });
        } catch (Exception e) {
            logger.error("Erreur chargement produits", e);
        }
    }

    private void initializeForm() {
        if (existingSale != null) {
            currentSale = existingSale;
            invoiceNumberField.setText(currentSale.getInvoiceNumber());
            customerComboBox.getSelectionModel().select(currentSale.getCustomer());
            saleDatePicker.setValue(currentSale.getSaleDate().toLocalDate());
            notesArea.setText(currentSale.getNotes());
            itemsList.setAll(currentSale.getItems());
            updateTotals();

            if (currentSale.getStatus() == SaleStatus.COMPLETED) {
                completeButton.setDisable(true);
                saveButton.setDisable(true);
            }
        } else {
            currentSale = new Sale();
            invoiceNumberField.setText(saleService.generateNextInvoiceNumber());
            saleDatePicker.setValue(LocalDate.now());
        }
    }

    @FXML
    private void handleAddItem() {
        Product product = productComboBox.getValue();
        String qtyText = quantityField.getText();
        String priceText = unitPriceField.getText();
        String discountText = discountField.getText();

        if (product == null) {
            showError("Erreur", "Sélectionnez un produit");
            return;
        }

        int quantity;
        BigDecimal unitPrice;
        BigDecimal discount = BigDecimal.ZERO;

        try {
            quantity = Integer.parseInt(qtyText);
            unitPrice = new BigDecimal(priceText);
            if (!discountText.trim().isEmpty()) {
                discount = new BigDecimal(discountText);
            }
        } catch (NumberFormatException e) {
            showError("Erreur", "Quantité, prix et remise doivent être des nombres valides");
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

        if (discount.compareTo(BigDecimal.ZERO) < 0) {
            showError("Erreur", "La remise ne peut pas être négative");
            return;
        }

        // Vérifier stock disponible
        if (product.getCurrentStock() < quantity) {
            showError("Erreur", "Stock insuffisant : " + product.getCurrentStock() + " disponibles");
            return;
        }

        // Vérifier si le produit existe déjà dans la liste
        Optional<SaleItem> existing = itemsList.stream()
            .filter(item -> item.getProduct().getId().equals(product.getId()))
            .findFirst();

        if (existing.isPresent()) {
            SaleItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            item.setUnitPrice(unitPrice);
            item.setDiscountAmount(discount);
            itemsTable.refresh();
        } else {
            SaleItem newItem = new SaleItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setUnitPrice(unitPrice);
            newItem.setDiscountAmount(discount);
            newItem.setSale(currentSale);
            itemsList.add(newItem);
        }

        quantityField.clear();
        unitPriceField.clear();
        discountField.clear();
        productComboBox.getSelectionModel().clearSelection();
        updateTotals();
    }

    @FXML
    private void handleRemoveItem() {
        SaleItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            itemsList.remove(selected);
            updateTotals();
        }
    }

    private void updateTotals() {
        BigDecimal subtotal = itemsList.stream()
            .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDiscount = itemsList.stream()
            .map(SaleItem::getDiscountAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal taxable = subtotal.subtract(totalDiscount);
        BigDecimal tax = taxable.multiply(new BigDecimal("0.20")); // TVA 20%
        BigDecimal total = taxable.add(tax);

        subtotalLabel.setText(String.format("Sous-total : %,.2f €", subtotal).replace(",", " ").replace(".", ","));
        totalDiscountLabel.setText(String.format("Remise : -,2f €", totalDiscount).replace(",", " ").replace(".", ","));
        taxLabel.setText(String.format("TVA (20%) : %,.2f €", tax).replace(",", " ").replace(".", ","));
        totalAmountLabel.setText(String.format("TOTAL : %,.2f €", total).replace(",", " ").replace(".", ","));
    }

    @FXML
    private void handleSave() {
        if (itemsList.isEmpty()) {
            showError("Erreur", "Ajoutez au moins un article");
            return;
        }

        try {
            currentSale.setInvoiceNumber(invoiceNumberField.getText());
            currentSale.setCustomer(customerComboBox.getValue());
            currentSale.setSaleDate(saleDatePicker.atStartOfDay());
            currentSale.setNotes(notesArea.getText());
            currentSale.setItems(itemsList);

            // Recalculer
            BigDecimal subtotal = itemsList.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalDiscount = itemsList.stream()
                .map(SaleItem::getDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal taxable = subtotal.subtract(totalDiscount);
            BigDecimal tax = taxable.multiply(new BigDecimal("0.20"));
            BigDecimal total = taxable.add(tax);

            currentSale.setSubtotal(subtotal);
            currentSale.setTotalDiscount(totalDiscount);
            currentSale.setTaxAmount(tax);
            currentSale.setTotalAmount(total);

            if (existingSale == null) {
                currentSale.setStatus(SaleStatus.DRAFT);
                saleService.createSale(currentSale);
                showInfo("Succès", "Devis créé : " + currentSale.getInvoiceNumber());
            } else {
                saleService.updateSale(currentSale);
                showInfo("Succès", "Vente modifiée");
            }

            closeWindow();
        } catch (Exception e) {
            logger.error("Erreur sauvegarde vente", e);
            showError("Erreur", "Impossible de sauvegarder : " + e.getMessage());
        }
    }

    @FXML
    private void handleComplete() {
        if (itemsList.isEmpty()) {
            showError("Erreur", "Ajoutez au moins un article");
            return;
        }

        try {
            handleSave(); // Sauvegarde d'abord

            // Finaliser la vente
            saleService.completeSale(currentSale.getId());
            showInfo("Succès", "Vente finalisée : " + currentSale.getInvoiceNumber());
            closeWindow();
        } catch (Exception e) {
            logger.error("Erreur finalisation vente", e);
            showError("Erreur", "Impossible de finaliser : " + e.getMessage());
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