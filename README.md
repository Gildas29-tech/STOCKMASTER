# StockMaster - Application de Gestion de Stocks et Ventes

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![Maven](https://img.shields.io/badge/Maven-3.9+-red)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-orange)
![License](https://img.shields.io/badge/License-MIT-green)

Application Desktop professionnelle pour la gestion intelligente des stocks et des ventes, développée en Java 21 avec JavaFX.

## 📋 Fonctionnalités principales

### 🔐 Authentification & Sécurité
- Connexion sécurisée avec hachage BCrypt
- Gestion des rôles et permissions (RBAC)
- Verrouillage de compte après échecs de connexion
- Journaux d'audit complets

### 👥 Gestion des utilisateurs
- **Administrateur** : Accès complet, gestion utilisateurs, configuration
- **Gestionnaire de stock** : Produits, catégories, fournisseurs, approvisionnements, inventaires
- **Vendeur** : Ventes, facturation, clients, consultation produits
- **Responsable commercial** : Rapports, statistiques, performances

### 📦 Gestion des produits
- Fiche produit complète (SKU, code-barres, prix, stock, seuil d'alerte)
- Catégories hiérarchiques
- Gestion des fournisseurs
- Alertes de stock bas / rupture
- Images produits

### 🚚 Approvisionnements
- Bons de commande fournisseurs
- Réception partielle ou totale
- Mise à jour automatique du stock
- Suivi des délais de livraison

### 💰 Ventes & Facturation
- Interface de vente rapide (POS)
- Panier multi-produits
- Remises et taxes configurables
- Génération de factures PDF
- Gestion des paiements (espèces, carte, chèque, virement, mobile money)
- Annulation et remboursement avec traçabilité

### 📊 Rapports & Tableau de bord
- Tableau de bord temps réel (KPIs, graphiques)
- Rapports journaliers / mensuels / annuels
- Top produits / Top clients
- Mouvements de stock
- Synthèse financière (CA, marge, paiements)
- Export PDF / CSV

### 📈 Mouvements de stock & Inventaire
- Traçabilité complète (entrées, sorties, ajustements)
- Inventaire physique
- Gestion des pertes, produits endommagés, expirés
- Valorisation du stock (PMP, FIFO)

## 🏗 Architecture

```
src/main/java/com/stockmaster/
├── config/          # Configuration (DB, Hibernate)
├── controller/      # Contrôleurs JavaFX
├── model/           # Entités JPA
├── presentation/    # Vues (FXML + Controllers)
├── repository/      # Couche d'accès aux données
├── report/          # Génération de rapports
├── security/        # Utilitaires sécurité
├── service/         # Logique métier
└── util/            # Utilitaires divers
```

**Pattern** : Architecture en couches (Presentation → Controller → Service → Repository → Model → Database)

## 🚀 Prérequis

- **Java 21** (JDK)
- Maven est fourni via le **Maven Wrapper** (`mvnw` / `mvnw.cmd`) et téléchargé automatiquement au premier lancement
- **PostgreSQL 15+** ou **MySQL 8.0+** (ou H2 pour développement)

## 📦 Installation

### 1. Cloner le projet
```bash
git clone https://github.com/Gildas29-tech/STOCKMASTER.git
cd STOCKMASTER
```

### 2. Configurer la base de données

#### Option A : PostgreSQL (recommandé)
```sql
CREATE DATABASE stockmaster;
CREATE USER stockmaster WITH PASSWORD 'stockmaster123';
GRANT ALL PRIVILEGES ON DATABASE stockmaster TO stockmaster;
```

Exécuter le script : `src/main/resources/sql/schema_postgresql.sql`

#### Option B : MySQL
```sql
CREATE DATABASE stockmaster CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'stockmaster'@'localhost' IDENTIFIED BY 'stockmaster123';
GRANT ALL PRIVILEGES ON stockmaster.* TO 'stockmaster'@'localhost';
```

Exécuter le script : `src/main/resources/sql/schema_mysql.sql`

#### Option C : H2 (développement rapide)
Aucune configuration nécessaire, la base est créée automatiquement.

### 3. Configurer l'application
Modifier `src/main/resources/database.properties` :
```properties
# PostgreSQL
db.driver=org.postgresql.Driver
db.url=jdbc:postgresql://localhost:5432/stockmaster
db.username=stockmaster
db.password=stockmaster123

# MySQL
# db.driver=com.mysql.cj.jdbc.Driver
# db.url=jdbc:mysql://localhost:3306/stockmaster?useSSL=false&serverTimezone=UTF-8
# db.username=stockmaster
# db.password=stockmaster123

# H2 (dév)
# db.driver=org.h2.Driver
# db.url=jdbc:h2:file:./data/stockmaster;DB_CLOSE_DELAY=-1
# db.username=sa
# db.password=
```

### 4. Compiler et lancer
Sous Windows PowerShell :
```bash
# Compiler
.\mvnw.cmd clean compile

# Lancer en développement
.\mvnw.cmd javafx:run

# Créer l'exécutable (JAR fat)
.\mvnw.cmd clean package
java -jar target\stockmaster-1.0.0.jar
```

Sous Linux ou macOS :
```bash
# Compiler
./mvnw clean compile

# Lancer en développement
./mvnw javafx:run

# Créer l'exécutable (JAR fat)
./mvnw clean package
java -jar target/stockmaster-1.0.0.jar
```

## 🔧 Profils Maven

Windows PowerShell :
```bash
# PostgreSQL (défaut)
.\mvnw.cmd clean package -Ppostgresql

# MySQL
.\mvnw.cmd clean package -Pmysql

# H2 (dév/test)
.\mvnw.cmd clean package -Ph2
```

Linux ou macOS :
```bash
./mvnw clean package -Ppostgresql
./mvnw clean package -Pmysql
./mvnw clean package -Ph2
```

## 👤 Comptes par défaut

| Utilisateur | Mot de passe | Rôle |
|-------------|--------------|------|
| `admin` | `admin123` | Administrateur |

> ⚠️ **Changez le mot de passe admin dès la première connexion !**

## 📁 Structure du projet

```
STOCKMASTER/
├── src/
│   ├── main/
│   │   ├── java/com/stockmaster/
│   │   ├── resources/
│   │   │   ├── fxml/          # Interfaces JavaFX
│   │   │   ├── css/           # Styles
│   │   │   ├── sql/           # Scripts BDD
│   │   │   ├── database.properties
│   │   │   └── logback.xml
│   └── test/
├── pom.xml
├── README.md
└── .gitignore
```

## 🧪 Tests

Windows PowerShell :
```bash
# Lancer les tests unitaires
.\mvnw.cmd test

# Rapport de couverture
.\mvnw.cmd jacoco:report
```

Linux ou macOS :
```bash
./mvnw test
./mvnw jacoco:report
```

## 📚 Documentation

- [Guide d'installation](docs/installation.md)
- [Manuel utilisateur](docs/user-guide.md)
- [Documentation technique](docs/technical.md)
- [API REST](docs/api.md) (futur)

## 🛠 Technologies utilisées

| Composant | Technologie |
|-----------|-------------|
| Langage | Java 21 |
| UI | JavaFX 21 |
| Build | Maven |
| ORM | Hibernate 6 / JPA 3 |
| BDD | PostgreSQL / MySQL / H2 |
| Pool connexions | HikariCP |
| Sécurité | BCrypt, BouncyCastle |
| Rapports | JasperReports, iText |
| JSON | Jackson |
| Logging | SLF4J + Logback |
| Mapping | MapStruct |
| Boilerplate | Lombok |

## 🤝 Contribution

1. Fork le projet
2. Créer une branche (`git checkout -b feature/nouvelle-fonctionnalite`)
3. Commit (`git commit -am 'Ajout nouvelle fonctionnalité'`)
4. Push (`git push origin feature/nouvelle-fonctionnalite`)
5. Créer une Pull Request

## 📄 Licence

Ce projet est sous licence MIT - voir le fichier [LICENSE](LICENSE) pour plus de détails.

## 👨‍💻 Auteur

**Gildas** - [@Gildas29-tech](https://github.com/Gildas29-tech)

## 🙏 Remerciements

- [JavaFX](https://openjfx.io/) pour l'UI moderne
- [Hibernate](https://hibernate.org/) pour l'ORM robuste
- [JasperReports](https://community.jaspersoft.com/) pour les rapports
- La communauté open source

---

⭐ **N'hésitez pas à mettre une étoile si ce projet vous est utile !**