-- ========================================
-- StockMaster - Schéma de base de données MySQL
-- ========================================

CREATE DATABASE IF NOT EXISTS stockmaster CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE stockmaster;

-- ========================================
-- Tables de référence
-- ========================================

-- Rôles
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB;

-- Permissions
CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    resource VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB;

-- Relation Rôle-Permission
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ========================================
-- Utilisateurs
-- ========================================

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_login TIMESTAMP NULL DEFAULT NULL,
    failed_login_attempts INT DEFAULT 0,
    locked_until TIMESTAMP NULL DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB;

-- Relation Utilisateur-Rôle
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ========================================
-- Catégories
-- ========================================

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    parent_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (parent_id) REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ========================================
-- Fournisseurs
-- ========================================

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE,
    contact_name VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100) UNIQUE,
    address VARCHAR(500),
    city VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    tax_id VARCHAR(50),
    payment_terms VARCHAR(100),
    notes VARCHAR(1000),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB;

-- ========================================
-- Clients
-- ========================================

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20) UNIQUE,
    address VARCHAR(500),
    city VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    tax_id VARCHAR(50),
    credit_limit DECIMAL(10,2) DEFAULT 0,
    current_balance DECIMAL(10,2) DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    notes VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB;

-- ========================================
-- Produits
-- ========================================

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku VARCHAR(50) NOT NULL UNIQUE,
    barcode VARCHAR(50) UNIQUE,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    category_id BIGINT NOT NULL,
    supplier_id BIGINT NULL,
    purchase_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    sale_price DECIMAL(10,2) NOT NULL DEFAULT 0,
    wholesale_price DECIMAL(10,2) NULL,
    quantity_in_stock INT NOT NULL DEFAULT 0,
    reserved_quantity INT NOT NULL DEFAULT 0,
    alert_threshold INT NOT NULL DEFAULT 10,
    max_stock_level INT NULL,
    unit VARCHAR(20) DEFAULT 'PCS',
    weight DECIMAL(8,3) NULL,
    dimensions VARCHAR(100) NULL,
    image_path VARCHAR(500) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    track_stock BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ========================================
-- Approvisionnements
-- ========================================

CREATE TABLE purchases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) NOT NULL UNIQUE,
    supplier_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    purchase_date DATE NOT NULL,
    expected_delivery_date DATE NULL,
    actual_delivery_date DATE NULL,
    status ENUM('DRAFT', 'ORDERED', 'PARTIAL', 'RECEIVED', 'CANCELLED', 'RETURNED') NOT NULL DEFAULT 'DRAFT',
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(12,2) DEFAULT 0,
    discount_amount DECIMAL(12,2) DEFAULT 0,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(12,2) DEFAULT 0,
    notes VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE purchase_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity_ordered INT NOT NULL,
    quantity_received INT NOT NULL DEFAULT 0,
    unit_price DECIMAL(10,2) NOT NULL,
    discount_percent DECIMAL(5,2) DEFAULT 0,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    tax_percent DECIMAL(5,2) DEFAULT 0,
    tax_amount DECIMAL(10,2) DEFAULT 0,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (purchase_id) REFERENCES purchases(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ========================================
-- Ventes
-- ========================================

CREATE TABLE sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    customer_id BIGINT NULL,
    user_id BIGINT NOT NULL,
    sale_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('DRAFT', 'PENDING', 'COMPLETED', 'CANCELLED', 'REFUNDED', 'PARTIAL_REFUND') NOT NULL DEFAULT 'DRAFT',
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(12,2) DEFAULT 0,
    discount_amount DECIMAL(12,2) DEFAULT 0,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(12,2) DEFAULT 0,
    change_amount DECIMAL(12,2) DEFAULT 0,
    notes VARCHAR(1000),
    cancelled_reason VARCHAR(500),
    cancelled_at TIMESTAMP NULL DEFAULT NULL,
    cancelled_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (cancelled_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE sale_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    discount_percent DECIMAL(5,2) DEFAULT 0,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    tax_percent DECIMAL(5,2) DEFAULT 0,
    tax_amount DECIMAL(10,2) DEFAULT 0,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ========================================
-- Paiements
-- ========================================

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) UNIQUE,
    sale_id BIGINT NULL,
    purchase_id BIGINT NULL,
    method ENUM('CASH', 'CARD', 'CHECK', 'TRANSFER', 'MOBILE_MONEY', 'CREDIT', 'OTHER') NOT NULL,
    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    amount DECIMAL(12,2) NOT NULL,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    received_by BIGINT NULL,
    transaction_id VARCHAR(100),
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE SET NULL,
    FOREIGN KEY (purchase_id) REFERENCES purchases(id) ON DELETE SET NULL,
    FOREIGN KEY (received_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ========================================
-- Mouvements de stock
-- ========================================

CREATE TABLE stock_movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    movement_type ENUM(
        'PURCHASE', 'PURCHASE_RETURN', 'SALE', 'SALE_RETURN',
        'ADJUSTMENT_IN', 'ADJUSTMENT_OUT', 'TRANSFER_IN', 'TRANSFER_OUT',
        'INITIAL_STOCK', 'INVENTORY', 'LOSS', 'DAMAGED', 'EXPIRED', 'PROMOTION'
    ) NOT NULL,
    quantity INT NOT NULL,
    quantity_before INT NOT NULL,
    quantity_after INT NOT NULL,
    unit_cost DECIMAL(10,2) NULL,
    total_cost DECIMAL(12,2) NULL,
    reference_type VARCHAR(30) NULL,
    reference_id BIGINT NULL,
    reference_number VARCHAR(50) NULL,
    user_id BIGINT NULL,
    movement_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ========================================
-- Journaux d'audit
-- ========================================

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    entity_name VARCHAR(100) NOT NULL,
    entity_id BIGINT NULL,
    action ENUM(
        'CREATE', 'READ', 'UPDATE', 'DELETE', 'LOGIN', 'LOGOUT', 'LOGIN_FAILED',
        'EXPORT', 'IMPORT', 'PRINT', 'APPROVE', 'REJECT', 'CANCEL', 'RESTORE',
        'PAYMENT', 'REFUND', 'INVENTORY', 'ADJUSTMENT', 'TRANSFER', 'OTHER'
    ) NOT NULL,
    old_values TEXT NULL,
    new_values TEXT NULL,
    ip_address VARCHAR(45) NULL,
    user_agent VARCHAR(500) NULL,
    action_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    details VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ========================================
-- Index
-- ========================================

-- Users
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_active ON users(is_active);

-- Categories
CREATE INDEX idx_categories_parent ON categories(parent_id);

-- Products
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_products_barcode ON products(barcode);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_supplier ON products(supplier_id);
CREATE INDEX idx_products_active ON products(is_active);
CREATE INDEX idx_products_stock ON products(quantity_in_stock);

-- Suppliers
CREATE INDEX idx_suppliers_name ON suppliers(name);
CREATE INDEX idx_suppliers_active ON suppliers(is_active);

-- Customers
CREATE INDEX idx_customers_code ON customers(code);
CREATE INDEX idx_customers_email ON customers(email);
CREATE INDEX idx_customers_phone ON customers(phone);
CREATE INDEX idx_customers_active ON customers(is_active);

-- Purchases
CREATE INDEX idx_purchases_supplier ON purchases(supplier_id);
CREATE INDEX idx_purchases_user ON purchases(user_id);
CREATE INDEX idx_purchases_date ON purchases(purchase_date);
CREATE INDEX idx_purchases_status ON purchases(status);
CREATE INDEX idx_purchases_reference ON purchases(reference);

-- Purchase Items
CREATE INDEX idx_purchase_items_purchase ON purchase_items(purchase_id);
CREATE INDEX idx_purchase_items_product ON purchase_items(product_id);

-- Sales
CREATE INDEX idx_sales_customer ON sales(customer_id);
CREATE INDEX idx_sales_user ON sales(user_id);
CREATE INDEX idx_sales_date ON sales(sale_date);
CREATE INDEX idx_sales_status ON sales(status);
CREATE INDEX idx_sales_invoice ON sales(invoice_number);

-- Sale Items
CREATE INDEX idx_sale_items_sale ON sale_items(sale_id);
CREATE INDEX idx_sale_items_product ON sale_items(product_id);

-- Payments
CREATE INDEX idx_payments_sale ON payments(sale_id);
CREATE INDEX idx_payments_purchase ON payments(purchase_id);
CREATE INDEX idx_payments_date ON payments(payment_date);
CREATE INDEX idx_payments_method ON payments(method);
CREATE INDEX idx_payments_status ON payments(status);

-- Stock Movements
CREATE INDEX idx_stock_movements_product_date ON stock_movements(product_id, movement_date);
CREATE INDEX idx_stock_movements_type ON stock_movements(movement_type);
CREATE INDEX idx_stock_movements_reference ON stock_movements(reference_type, reference_id);
CREATE INDEX idx_stock_movements_user ON stock_movements(user_id);

-- Audit Logs
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_name, entity_id);
CREATE INDEX idx_audit_logs_user_date ON audit_logs(user_id, action_date);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);
CREATE INDEX idx_audit_logs_date ON audit_logs(action_date);

-- ========================================
-- Vues utiles
-- ========================================

-- Vue stock faible
CREATE OR REPLACE VIEW v_low_stock AS
SELECT p.id, p.sku, p.name, p.category_id, c.name as category_name,
       p.quantity_in_stock, p.reserved_quantity,
       (p.quantity_in_stock - p.reserved_quantity) as available_quantity,
       p.alert_threshold, p.supplier_id, s.name as supplier_name
FROM products p
LEFT JOIN categories c ON p.category_id = c.id
LEFT JOIN suppliers s ON p.supplier_id = s.id
WHERE p.track_stock = TRUE
  AND p.deleted = FALSE
  AND (p.quantity_in_stock - p.reserved_quantity) <= p.alert_threshold;

-- Vue ventes journalières
CREATE OR REPLACE VIEW v_daily_sales AS
SELECT DATE(sale_date) as sale_day,
       COUNT(*) as sales_count,
       SUM(total_amount) as total_amount,
       SUM(paid_amount) as total_paid
FROM sales
WHERE status = 'COMPLETED' AND deleted = FALSE
GROUP BY DATE(sale_date);

-- Vue top produits
CREATE OR REPLACE VIEW v_top_products AS
SELECT p.id, p.sku, p.name, p.category_id,
       SUM(si.quantity) as total_quantity_sold,
       SUM(si.quantity * si.unit_price) as total_revenue
FROM products p
JOIN sale_items si ON p.id = si.product_id
JOIN sales s ON si.sale_id = s.id
WHERE s.status = 'COMPLETED'
  AND s.deleted = FALSE
  AND p.deleted = FALSE
GROUP BY p.id, p.sku, p.name, p.category_id
ORDER BY total_quantity_sold DESC;

-- ========================================
-- Données initiales
-- ========================================

-- Permissions de base
INSERT INTO permissions (name, description, resource, action) VALUES
('USER_CREATE', 'Créer des utilisateurs', 'USER', 'CREATE'),
('USER_READ', 'Voir les utilisateurs', 'USER', 'READ'),
('USER_UPDATE', 'Modifier les utilisateurs', 'USER', 'UPDATE'),
('USER_DELETE', 'Supprimer les utilisateurs', 'USER', 'DELETE'),
('ROLE_CREATE', 'Créer des rôles', 'ROLE', 'CREATE'),
('ROLE_READ', 'Voir les rôles', 'ROLE', 'READ'),
('ROLE_UPDATE', 'Modifier les rôles', 'ROLE', 'UPDATE'),
('ROLE_DELETE', 'Supprimer les rôles', 'ROLE', 'DELETE'),
('PRODUCT_CREATE', 'Créer des produits', 'PRODUCT', 'CREATE'),
('PRODUCT_READ', 'Voir les produits', 'PRODUCT', 'READ'),
('PRODUCT_UPDATE', 'Modifier les produits', 'PRODUCT', 'UPDATE'),
('PRODUCT_DELETE', 'Supprimer les produits', 'PRODUCT', 'DELETE'),
('CATEGORY_CREATE', 'Créer des catégories', 'CATEGORY', 'CREATE'),
('CATEGORY_READ', 'Voir les catégories', 'CATEGORY', 'READ'),
('CATEGORY_UPDATE', 'Modifier les catégories', 'CATEGORY', 'UPDATE'),
('CATEGORY_DELETE', 'Supprimer les catégories', 'CATEGORY', 'DELETE'),
('SUPPLIER_CREATE', 'Créer des fournisseurs', 'SUPPLIER', 'CREATE'),
('SUPPLIER_READ', 'Voir les fournisseurs', 'SUPPLIER', 'READ'),
('SUPPLIER_UPDATE', 'Modifier les fournisseurs', 'SUPPLIER', 'UPDATE'),
('SUPPLIER_DELETE', 'Supprimer les fournisseurs', 'SUPPLIER', 'DELETE'),
('CUSTOMER_CREATE', 'Créer des clients', 'CUSTOMER', 'CREATE'),
('CUSTOMER_READ', 'Voir les clients', 'CUSTOMER', 'READ'),
('CUSTOMER_UPDATE', 'Modifier les clients', 'CUSTOMER', 'UPDATE'),
('CUSTOMER_DELETE', 'Supprimer les clients', 'CUSTOMER', 'DELETE'),
('PURCHASE_CREATE', 'Créer des approvisionnements', 'PURCHASE', 'CREATE'),
('PURCHASE_READ', 'Voir les approvisionnements', 'PURCHASE', 'READ'),
('PURCHASE_UPDATE', 'Modifier les approvisionnements', 'PURCHASE', 'UPDATE'),
('PURCHASE_DELETE', 'Supprimer les approvisionnements', 'PURCHASE', 'DELETE'),
('PURCHASE_RECEIVE', 'Réceptionner les approvisionnements', 'PURCHASE', 'RECEIVE'),
('SALE_CREATE', 'Créer des ventes', 'SALE', 'CREATE'),
('SALE_READ', 'Voir les ventes', 'SALE', 'READ'),
('SALE_UPDATE', 'Modifier les ventes', 'SALE', 'UPDATE'),
('SALE_DELETE', 'Supprimer les ventes', 'SALE', 'DELETE'),
('SALE_COMPLETE', 'Finaliser les ventes', 'SALE', 'COMPLETE'),
('SALE_CANCEL', 'Annuler les ventes', 'SALE', 'CANCEL'),
('SALE_REFUND', 'Rembourser les ventes', 'SALE', 'REFUND'),
('PAYMENT_CREATE', 'Enregistrer des paiements', 'PAYMENT', 'CREATE'),
('PAYMENT_READ', 'Voir les paiements', 'PAYMENT', 'READ'),
('STOCK_READ', 'Voir le stock', 'STOCK', 'READ'),
('STOCK_ADJUST', 'Ajuster le stock', 'STOCK', 'ADJUST'),
('STOCK_INVENTORY', 'Faire l''inventaire', 'STOCK', 'INVENTORY'),
('REPORT_READ', 'Voir les rapports', 'REPORT', 'READ'),
('REPORT_EXPORT', 'Exporter les rapports', 'REPORT', 'EXPORT'),
('ADMIN_ACCESS', 'Accès à l''administration', 'ADMIN', 'ACCESS'),
('AUDIT_READ', 'Voir les logs d''audit', 'AUDIT', 'READ');

-- Rôles par défaut
INSERT INTO roles (name, description) VALUES
('ADMIN', 'Administrateur - Accès complet au système'),
('STOCK_MANAGER', 'Gestionnaire de stock - Gestion produits, approvisionnements, inventaires'),
('SELLER', 'Vendeur - Ventes, facturation, clients'),
('SALES_MANAGER', 'Responsable commercial - Rapports, statistiques, performances');

-- Admin : toutes les permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p WHERE r.name = 'ADMIN';

-- Stock Manager
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'STOCK_MANAGER'
AND p.name IN (
    'PRODUCT_CREATE', 'PRODUCT_READ', 'PRODUCT_UPDATE', 'PRODUCT_DELETE',
    'CATEGORY_CREATE', 'CATEGORY_READ', 'CATEGORY_UPDATE', 'CATEGORY_DELETE',
    'SUPPLIER_CREATE', 'SUPPLIER_READ', 'SUPPLIER_UPDATE', 'SUPPLIER_DELETE',
    'PURCHASE_CREATE', 'PURCHASE_READ', 'PURCHASE_UPDATE', 'PURCHASE_RECEIVE',
    'STOCK_READ', 'STOCK_ADJUST', 'STOCK_INVENTORY',
    'REPORT_READ', 'REPORT_EXPORT'
);

-- Seller
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'SELLER'
AND p.name IN (
    'PRODUCT_READ', 'CATEGORY_READ',
    'CUSTOMER_CREATE', 'CUSTOMER_READ', 'CUSTOMER_UPDATE',
    'SALE_CREATE', 'SALE_READ', 'SALE_COMPLETE', 'SALE_CANCEL',
    'PAYMENT_CREATE', 'PAYMENT_READ',
    'REPORT_READ'
);

-- Sales Manager
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r, permissions p
WHERE r.name = 'SALES_MANAGER'
AND p.name IN (
    'PRODUCT_READ', 'CATEGORY_READ',
    'CUSTOMER_READ', 'SUPPLIER_READ',
    'SALE_READ', 'PURCHASE_READ',
    'PAYMENT_READ',
    'STOCK_READ',
    'REPORT_READ', 'REPORT_EXPORT',
    'AUDIT_READ'
);

-- Utilisateur admin par défaut (mot de passe: admin123)
INSERT INTO users (username, password_hash, email, full_name, is_active)
VALUES ('admin', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj/RK.PZvO.S', 'admin@stockmaster.local', 'Administrateur', TRUE);

-- Assigner rôle admin
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ADMIN';

-- Catégories par défaut
INSERT INTO categories (code, name, description) VALUES
('ELEC', 'Électronique', 'Produits électroniques et high-tech'),
('CLOT', 'Vêtements', 'Vêtements et accessoires'),
('FOOD', 'Alimentaire', 'Produits alimentaires et boissons'),
('HOME', 'Maison', 'Articles pour la maison et décoration'),
('SPORT', 'Sport', 'Articles de sport et loisirs'),
('BOOK', 'Livres', 'Livres, magazines et papeterie'),
('BEAU', 'Beauté', 'Cosmétiques et produits de beauté'),
('TOYS', 'Jouets', 'Jouets et jeux pour enfants');

-- Fournisseurs exemples
INSERT INTO suppliers (name, contact_name, phone, email, address, city, country, payment_terms) VALUES
('TechDistrib SARL', 'Jean Dupont', '01 23 45 67 89', 'contact@techdistrib.fr', '123 Rue de la Tech', 'Paris', 'France', '30 jours'),
('FashionWholesale', 'Marie Martin', '01 98 76 54 32', 'sales@fashionwholesale.com', '456 Avenue de la Mode', 'Lyon', 'France', '45 jours'),
('FoodSupply Co', 'Pierre Durand', '02 34 56 78 90', 'orders@foodsupply.fr', '789 Boulevard Alimentaire', 'Marseille', 'France', '15 jours');

-- Clients exemples
INSERT INTO customers (code, first_name, last_name, email, phone, address, city, credit_limit) VALUES
('CLI001', 'Ahmed', 'Benali', 'ahmed.benali@email.com', '06 12 34 56 78', '10 Rue des Clients', 'Paris', 5000),
('CLI002', 'Sophie', 'Leroy', 'sophie.leroy@email.com', '06 23 45 67 89', '25 Avenue des Acheteurs', 'Lyon', 3000),
('CLI003', 'Mohamed', 'Kone', 'mohamed.kone@email.com', '07 34 56 78 90', '5 Boulevard du Commerce', 'Marseille', 2000);

-- Produits exemples
INSERT INTO products (sku, barcode, name, description, category_id, supplier_id, purchase_price, sale_price, wholesale_price, quantity_in_stock, alert_threshold, unit) VALUES
('ELEC-001', '300000000001', 'Smartphone Galaxy S24', 'Dernier smartphone Samsung 128Go', 1, 1, 650.00, 899.00, 820.00, 15, 5, 'PCS'),
('ELEC-002', '300000000002', 'Écouteurs Sans Fil Pro', 'Écouteurs à réduction de bruit active', 1, 1, 85.00, 179.00, 150.00, 30, 10, 'PCS'),
('CLOT-001', '300000000003', 'T-Shirt Coton Bio', 'T-shirt 100% coton biologique, plusieurs couleurs', 2, 2, 8.50, 24.90, 18.00, 100, 20, 'PCS'),
('CLOT-002', '300000000004', 'Jean Slim Homme', 'Jean coupe slim, denim stretch', 2, 2, 22.00, 59.90, 45.00, 50, 15, 'PCS'),
('FOOD-001', '300000000005', 'Café Arabica 1kg', 'Café en grains 100% Arabica torréfaction artisanale', 3, 3, 12.00, 24.90, 20.00, 40, 10, 'KG'),
('FOOD-002', '300000000006', 'Thé Vert Bio 100g', 'Thé vert biologique qualité supérieure', 3, 3, 4.50, 12.90, 9.50, 60, 15, 'PCS'),
('HOME-001', '300000000007', 'Lampe LED Bureau', 'Lampe de bureau LED tactile 3 intensités', 4, 1, 18.00, 39.90, 32.00, 25, 8, 'PCS'),
('SPORT-001', '300000000008', 'Tapis de Yoga', 'Tapis antidérapant 6mm écologique', 5, NULL, 15.00, 34.90, 28.00, 20, 5, 'PCS');