package com.stockmaster.presentation;

import com.stockmaster.StockMasterApplication;
import com.stockmaster.model.User;
import com.stockmaster.service.UserService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Contrôleur pour la page de connexion.
 */
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    private final SessionFactory sessionFactory;
    private final StockMasterApplication application;
    private UserService userService;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberMeCheckBox;

    @FXML
    private Hyperlink forgotPasswordLink;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    @FXML
    private Label versionLabel;

    public LoginController(SessionFactory sessionFactory, StockMasterApplication application) {
        this.sessionFactory = sessionFactory;
        this.application = application;
    }

    @FXML
    public void initialize() {
        this.userService = new UserService(
                new com.stockmaster.repository.UserRepository(sessionFactory),
                new com.stockmaster.repository.RoleRepository(sessionFactory),
                new com.stockmaster.service.AuditLogService(
                        new com.stockmaster.repository.AuditLogRepository(sessionFactory)
                )
        );

        // Gestion de la touche Entrée
        usernameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                passwordField.requestFocus();
            }
        });

        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleLogin();
            }
        });

        // Focus initial
        Platform.runLater(() -> usernameField.requestFocus());

        versionLabel.setText("Version 1.0.0 - " + java.time.LocalDate.now().getYear());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        setLoading(true);
        errorLabel.setVisible(false);

        // Authentification en arrière-plan
        new Thread(() -> {
            try {
                var userOpt = userService.authenticate(username, password);
                Platform.runLater(() -> {
                    setLoading(false);
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();
                        logger.info("Connexion réussie pour : {}", user.getUsername());
                        application.showMainView(user.getUsername(), getPrimaryRole(user));
                    } else {
                        showError("Nom d'utilisateur ou mot de passe incorrect");
                        passwordField.clear();
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    setLoading(false);
                    logger.error("Erreur lors de la connexion", e);
                    showError("Erreur de connexion : " + e.getMessage());
                });
            }
        }).start();
    }

    private String getPrimaryRole(User user) {
        return user.getRoles().stream()
                .findFirst()
                .map(role -> role.getName())
                .orElse("USER");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        passwordField.clear();
    }

    private void setLoading(boolean loading) {
        loginButton.setDisable(loading);
        loginButton.setText(loading ? "Connexion..." : "Se connecter");
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
    }

    @FXML
    private void handleForgotPassword() {
        // TODO: Implémenter la récupération de mot de passe
        showError("Fonctionnalité non implémentée");
    }
}