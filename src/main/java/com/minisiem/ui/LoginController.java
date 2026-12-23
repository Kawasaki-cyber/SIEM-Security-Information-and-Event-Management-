package com.minisiem.ui;

import com.minisiem.model.User;
import com.minisiem.service.AuthService;
import com.minisiem.service.Session;
import java.util.Optional;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    private final AuthService authService = new AuthService();

    @FXML
    private void onLogin() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getText().toCharArray();
        if (username.isEmpty() || password.length == 0) {
            errorLabel.setText("Saisissez le nom d'utilisateur et le mot de passe.");
            return;
        }

        loginButton.setDisable(true);
        errorLabel.setText("");

        // Hashing + DB access must not run on the UI thread
        Task<Optional<User>> task = new Task<>() {
            @Override
            protected Optional<User> call() throws Exception {
                return authService.login(username, password);
            }
        };

        task.setOnSucceeded(e -> {
            Optional<User> user = task.getValue();
            if (user.isPresent()) {
                Session.login(user.get());
                try {
                    Navigator.show(loginButton, "dashboard.fxml", "Mini-SIEM - Tableau de bord");
                } catch (Exception ex) {
                    errorLabel.setText("Erreur d'affichage : " + ex.getMessage());
                    loginButton.setDisable(false);
                }
            } else {
                errorLabel.setText("Identifiants incorrects.");
                passwordField.clear();
                loginButton.setDisable(false);
            }
        });

        task.setOnFailed(e -> {
            task.getException().printStackTrace();
            errorLabel.setText("Impossible de joindre la base de données (XAMPP démarré ?).");
            loginButton.setDisable(false);
        });

        Thread thread = new Thread(task, "login-thread");
        thread.setDaemon(true);
        thread.start();
    }
}
