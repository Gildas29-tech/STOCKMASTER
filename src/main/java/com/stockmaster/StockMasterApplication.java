package com.stockmaster;

import com.stockmaster.config.DatabaseConfig;
import com.stockmaster.config.HibernateConfig;
import com.stockmaster.presentation.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée principal de l'application StockMaster.
 */
public class StockMasterApplication extends Application {

    private static final Logger logger = LoggerFactory.getLogger(StockMasterApplication.class);

    private Stage primaryStage;
    private HibernateConfig hibernateConfig;
    private DatabaseConfig databaseConfig;

    public HibernateConfig getHibernateConfig() {
        return hibernateConfig;
    }

    public SessionFactory getSessionFactory() {
        return hibernateConfig != null ? hibernateConfig.getSessionFactory() : null;
    }

    @Override
    public void init() {
        logger.info("Initialisation de StockMaster...");
        databaseConfig = new DatabaseConfig();
        hibernateConfig = new HibernateConfig(databaseConfig);
        hibernateConfig.initialize();
        logger.info("Base de données initialisée avec succès");
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("StockMaster - Gestion de Stocks et Ventes");
        this.primaryStage.setMinWidth(1024);
        this.primaryStage.setMinHeight(768);

        try {
            showLoginView();
            this.primaryStage.show();
            logger.info("Application démarrée avec succès");
        } catch (Exception e) {
            logger.error("Erreur au démarrage de l'application", e);
            showErrorDialog("Erreur de démarrage", "Impossible de démarrer l'application : " + e.getMessage());
        }
    }

    private void showLoginView() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        loader.setControllerFactory(controllerClass -> {
            if (controllerClass == LoginController.class) {
                return new LoginController(hibernateConfig.getSessionFactory(), this);
            }
            try {
                return controllerClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/main.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    public void showMainView(String username, String role) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            loader.setControllerFactory(controllerClass -> {
                try {
                    return controllerClass.getDeclaredConstructor(StockMasterApplication.class, String.class, String.class)
                            .newInstance(this, username, role);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/main.css").toExternalForm());
            primaryStage.setScene(scene);
        } catch (Exception e) {
            logger.error("Erreur lors du chargement de la vue principale", e);
            showErrorDialog("Erreur", "Impossible de charger l'interface principale : " + e.getMessage());
        }
    }

    public void logout() {
        showLoginView();
    }

    private void showErrorDialog(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        logger.info("Arrêt de StockMaster...");
        if (hibernateConfig != null) {
            hibernateConfig.close();
        }
        logger.info("Application arrêtée proprement");
    }

    public static void main(String[] args) {
        launch(args);
    }
}