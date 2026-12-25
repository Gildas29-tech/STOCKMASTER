package com.stockmaster.presentation;

import com.stockmaster.StockMasterApplication;
import com.stockmaster.model.User;
import com.stockmaster.report.ReportGenerator;
import com.stockmaster.service.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur principal de l'application.
 */
public class MainController {

    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    private final StockMasterApplication application;
    private final String username;
    private final String role;
    private final SessionFactory sessionFactory;

    private UserService userService;
    private CategoryService categoryService;
    private ProductService productService;
    private SupplierService supplierService;
    private CustomerService customerService;
    private PurchaseService purchaseService;
    private SaleService saleService;
    private StockMovementService stockMovementService;
    private PaymentService paymentService;
    private ReportService reportService;

    @FXML
    private BorderPane root;

    @FXML
    private Label appTitleLabel;

    @FXML
    private Label userInfoLabel;

    @FXML
    private Button logoutButton;

    @FXML
    private VBox sidebar;

    @FXML
    private Label sidebarTitle;

    @FXML
    private VBox menuContainer;

    @FXML
    private TabPane mainTabPane;

    @FXML
    private Tab dashboardTab;

    @FXML
    private BorderPane dashboardContent;

    @FXML
    private Label statusLabel;

    @FXML
    private Label dbStatusLabel;

    private final Map<String, Tab> openTabs = new HashMap<>();

    public MainController(StockMasterApplication application, String username, String role) {
        this.application = application;
        this.username = username;
        this.role = role;
        this.sessionFactory = application.getSessionFactory();
    }

    @FXML
    public void initialize() {
        initializeServices();
        setupUI();
        loadDashboard();
        buildMenu();
    }

    private void initializeServices() {
        // Repositories
        var userRepository = new com.stockmaster.repository.UserRepository(sessionFactory);
        var roleRepository = new com.stockmaster.repository.RoleRepository(sessionFactory);
        var permissionRepository = new com.stockmaster.repository.PermissionRepository(sessionFactory);
        var categoryRepository = new com.stockmaster.repository.CategoryRepository(sessionFactory);
        var productRepository = new com.stockmaster.repository.ProductRepository(sessionFactory);
        var supplierRepository = new com.stockmaster.repository.SupplierRepository(sessionFactory);
        var customerRepository = new com.stockmaster.repository.CustomerRepository(sessionFactory);
        var purchaseRepository = new com.stockmaster.repository.PurchaseRepository(sessionFactory);
        var saleRepository = new com.stockmaster.repository.SaleRepository(sessionFactory);
        var paymentRepository = new com.stockmaster.repository.PaymentRepository(sessionFactory);
        var stockMovementRepository = new com.stockmaster.repository.StockMovementRepository(sessionFactory);
        var auditLogRepository = new com.stockmaster.repository.AuditLogRepository(sessionFactory);

        // Services
        var auditLogService = new com.stockmaster.service.AuditLogService(auditLogRepository);
        var stockMovementService = new com.stockmaster.service.StockMovementService(
                stockMovementRepository, productRepository, auditLogService);

        this.userService = new UserService(userRepository, roleRepository, auditLogService);
        this.categoryService = new CategoryService(categoryRepository, auditLogService);
        this.productService = new ProductService(productRepository, categoryRepository, supplierRepository, auditLogService, stockMovementService);
        this.supplierService = new SupplierService(supplierRepository, auditLogService);
        this.customerService = new CustomerService(customerRepository, auditLogService);
        this.purchaseService = new PurchaseService(purchaseRepository, productRepository, supplierRepository, stockMovementService, auditLogService);
        this.saleService = new SaleService(saleRepository, productRepository, customerRepository, stockMovementService, new com.stockmaster.service.PaymentService(paymentRepository, auditLogService), auditLogService);
        this.paymentService = new com.stockmaster.service.PaymentService(paymentRepository, auditLogService);
        this.stockMovementService = stockMovementService;
        this.reportService = new ReportService(
                saleRepository, purchaseRepository, productRepository,
                customerRepository, supplierRepository, paymentRepository,
                stockMovementRepository, auditLogRepository,
                new ReportGenerator()
        );
    }

    private void setupUI() {
        appTitleLabel.setText("StockMaster");
        userInfoLabel.setText(username + " (" + role + ")");
        statusLabel.setText("Prêt");
        dbStatusLabel.setText("DB: Connectée");
    }

    private void buildMenu() {
        menuContainer.getChildren().clear();

        // Menu Dashboard
        addMenuItem("Tableau de bord", "dashboard", this::loadDashboard);

        // Menu Produits
        if (hasPermission("PRODUCT_READ")) {
            addMenuSeparator("GESTION DES PRODUITS");
            addMenuItem("Produits", "products", this::loadProducts);
            addMenuItem("Catégories", "categories", this::loadCategories);
            addMenuItem("Alertes de stock", "stock-alerts", this::loadStockAlerts);
        }

        // Menu Approvisionnements
        if (hasPermission("PURCHASE_READ")) {
            addMenuSeparator("APPROVISIONNEMENTS");
            addMenuItem("Nouvel approvisionnement", "new-purchase", this::loadNewPurchase);
            addMenuItem("Liste des approvisionnements", "purchases", this::loadPurchases);
            addMenuItem("Réceptions en attente", "pending-receipts", this::loadPendingReceipts);
        }

        // Menu Ventes
        if (hasPermission("SALE_READ")) {
            addMenuSeparator("VENTES");
            addMenuItem("Nouvelle vente", "new-sale", this::loadNewSale);
            addMenuItem("Liste des ventes", "sales", this::loadSales);
            addMenuItem("Factures", "invoices", this::loadInvoices);
        }

        // Menu Clients/Fournisseurs
        if (hasPermission("CUSTOMER_READ") || hasPermission("SUPPLIER_READ")) {
            addMenuSeparator("TIERS");
            if (hasPermission("CUSTOMER_READ")) {
                addMenuItem("Clients", "customers", this::loadCustomers);
            }
            if (hasPermission("SUPPLIER_READ")) {
                addMenuItem("Fournisseurs", "suppliers", this::loadSuppliers);
            }
        }

        // Menu Rapports
        if (hasPermission("REPORT_READ")) {
            addMenuSeparator("RAPPORTS");
            addMenuItem("Ventes", "report-sales", () -> loadReport("sales"));
            addMenuItem("Stock", "report-stock", () -> loadReport("stock"));
            addMenuItem("Financier", "report-financial", () -> loadReport("financial"));
            addMenuItem("Mouvements de stock", "report-movements", () -> loadReport("movements"));
        }

        // Menu Administration
        if (hasPermission("ADMIN")) {
            addMenuSeparator("ADMINISTRATION");
            addMenuItem("Utilisateurs", "users", this::loadUsers);
            addMenuItem("Rôles et permissions", "roles", this::loadRoles);
            addMenuItem("Journaux d'audit", "audit-logs", this::loadAuditLogs);
        }
    }

    private void addMenuItem(String text, String id, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("menu-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> action.run());
        menuContainer.getChildren().add(btn);
    }

    private void addMenuSeparator(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("menu-separator");
        VBox.setMargin(label, new javafx.geometry.Insets(10, 0, 5, 0));
        menuContainer.getChildren().add(label);
    }

    private boolean hasPermission(String permission) {
        // TODO: Implémenter la vérification réelle des permissions
        // Pour l'instant, tout afficher selon le rôle
        return switch (role) {
            case "ADMIN" -> true;
            case "STOCK_MANAGER" -> !permission.equals("ADMIN");
            case "SELLER" -> permission.equals("PRODUCT_READ") || permission.equals("SALE_READ") || permission.equals("CUSTOMER_READ");
            case "SALES_MANAGER" -> permission.equals("SALE_READ") || permission.equals("REPORT_READ") || permission.equals("CUSTOMER_READ");
            default -> false;
        };
    }

    private void loadDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            loader.setControllerFactory(c -> new DashboardController(reportService));
            dashboardContent.setCenter(loader.load());
            statusLabel.setText("Tableau de bord chargé");
        } catch (IOException e) {
            logger.error("Erreur chargement dashboard", e);
            showError("Erreur", "Impossible de charger le tableau de bord");
        }
    }

    private void loadProducts() {
        openTab("Produits", "products", "/fxml/products.fxml", c -> new ProductsController(productService, categoryService, supplierService));
    }

    private void loadCategories() {
        openTab("Catégories", "categories", "/fxml/categories.fxml", c -> new CategoriesController(categoryService));
    }

    private void loadStockAlerts() {
        openTab("Alertes de stock", "stock-alerts", "/fxml/stock_alerts.fxml", c -> new StockAlertsController(productService));
    }

    private void loadNewPurchase() {
        openTab("Nouvel approvisionnement", "new-purchase", "/fxml/purchase_form.fxml", c -> new PurchaseFormController(purchaseService, supplierService, productService, null));
    }

    private void loadPurchases() {
        openTab("Approvisionnements", "purchases", "/fxml/purchases.fxml", c -> new PurchasesController(purchaseService));
    }

    private void loadPendingReceipts() {
        openTab("Réceptions en attente", "pending-receipts", "/fxml/pending_receipts.fxml", c -> new PendingReceiptsController(purchaseService));
    }

    private void loadNewSale() {
        openTab("Nouvelle vente", "new-sale", "/fxml/sale_form.fxml", c -> new SaleFormController(saleService, productService, customerService, paymentService, null));
    }

    private void loadSales() {
        openTab("Ventes", "sales", "/fxml/sales.fxml", c -> new SalesController(saleService));
    }

    private void loadInvoices() {
        openTab("Factures", "invoices", "/fxml/invoices.fxml", c -> new InvoicesController(saleService));
    }

    private void loadCustomers() {
        openTab("Clients", "customers", "/fxml/customers.fxml", c -> new CustomersController(customerService));
    }

    private void loadSuppliers() {
        openTab("Fournisseurs", "suppliers", "/fxml/suppliers.fxml", c -> new SuppliersController(supplierService));
    }

    private void loadReport(String type) {
        openTab("Rapport " + type, "report-" + type, "/fxml/report.fxml", c -> new ReportController(reportService, type));
    }

    private void loadUsers() {
        openTab("Utilisateurs", "users", "/fxml/users.fxml", c -> new UsersController(userService, roleService()));
    }

    private void loadRoles() {
        openTab("Rôles et permissions", "roles", "/fxml/roles.fxml", c -> new RolesController(roleService()));
    }

    private void loadAuditLogs() {
        openTab("Journaux d'audit", "audit-logs", "/fxml/audit_logs.fxml", c -> new AuditLogsController(new com.stockmaster.repository.AuditLogRepository(sessionFactory)));
    }

    private RoleService roleService() {
        return new RoleService(
                new com.stockmaster.repository.RoleRepository(sessionFactory),
                new com.stockmaster.repository.PermissionRepository(sessionFactory),
                new com.stockmaster.service.AuditLogService(new com.stockmaster.repository.AuditLogRepository(sessionFactory))
        );
    }

    private void openTab(String title, String id, String fxmlPath, java.util.function.Function<Class<?>, Object> controllerFactory) {
        if (openTabs.containsKey(id)) {
            mainTabPane.getSelectionModel().select(openTabs.get(id));
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(controllerFactory);
            Tab tab = new Tab(title);
            tab.setContent(loader.load());
            tab.setOnClosed(e -> openTabs.remove(id));
            mainTabPane.getTabs().add(tab);
            openTabs.put(id, tab);
            mainTabPane.getSelectionModel().select(tab);
            statusLabel.setText(title + " ouvert");
        } catch (IOException e) {
            logger.error("Erreur ouverture onglet {}", id, e);
            showError("Erreur", "Impossible d'ouvrir : " + title);
        }
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Déconnexion");
        confirm.setHeaderText("Confirmer la déconnexion");
        confirm.setContentText("Êtes-vous sûr de vouloir vous déconnecter ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                application.logout();
            }
        });
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}