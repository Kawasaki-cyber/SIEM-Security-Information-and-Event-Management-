package com.minisiem.ui;

import com.minisiem.model.User;
import com.minisiem.service.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Placeholder: will later hold the alert table, filters and charts. */
public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private Button importButton;
    @FXML private Button historyButton;
    @FXML private Button usersButton;
    @FXML private Button logoutButton;

    @FXML
    private void initialize() {
        User user = Session.getCurrentUser();
        welcomeLabel.setText("Bienvenue, " + user.username());
        roleLabel.setText("Rôle : " + user.role());
        // Role-based access: only the administrator sees user management
        usersButton.setVisible(Session.isAdmin());
        usersButton.setManaged(Session.isAdmin());
    }

    @FXML
    private void onImport() throws Exception {
        Navigator.show(importButton, "import.fxml", "Mini-SIEM - Import de logs");
    }

    @FXML
    private void onHistory() throws Exception {
        Navigator.show(historyButton, "history.fxml", "Mini-SIEM - Historique sandbox");
    }

    @FXML
    private void onLogout() throws Exception {
        Session.logout();
        Navigator.show(logoutButton, "login.fxml", "Mini-SIEM - Connexion");
    }
}
