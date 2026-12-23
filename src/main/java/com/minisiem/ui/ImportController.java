package com.minisiem.ui;

import com.minisiem.sandbox.SandboxResult;
import com.minisiem.service.ImportService;
import com.minisiem.service.Session;
import java.io.File;
import java.nio.file.Path;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.FileChooser;

public class ImportController {

    @FXML private ChoiceBox<String> typeBox;
    @FXML private Label fileLabel;
    @FXML private Button chooseButton;
    @FXML private Button analyzeButton;
    @FXML private Button backButton;
    @FXML private ProgressBar progress;
    @FXML private Label resultLabel;

    private final ImportService importService = new ImportService();
    private Path selectedFile;

    @FXML
    private void initialize() {
        typeBox.getItems().addAll("SSH", "APACHE", "AUTH");
        typeBox.setValue("SSH");
        progress.managedProperty().bind(progress.visibleProperty());
        progress.setVisible(false);
        analyzeButton.setDisable(true);
    }

    @FXML
    private void onChoose() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir un fichier de logs");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers de logs (*.log, *.txt)", "*.log", "*.txt"));
        // TEST ONLY: lets you pick .exe / .pdf to check that SandboxManager refuses them.
        // Remove these 2 lines before the final version.
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Tous les fichiers (test)", "*.*"));
        File file = chooser.showOpenDialog(chooseButton.getScene().getWindow());
        if (file != null) {
            selectedFile = file.toPath();
            fileLabel.setText(file.getName());
            analyzeButton.setDisable(false);
            resultLabel.setText("");
        }
    }

    @FXML
    private void onAnalyze() {
        if (selectedFile == null) return;
        Path file = selectedFile;
        String type = typeBox.getValue();
        int userId = Session.getCurrentUser().id();
        setBusy(true);
        resultLabel.setText("");

        // The sandbox runs in a separate process, but we still wait for it off the UI thread
        Task<SandboxResult> task = new Task<>() {
            @Override
            protected SandboxResult call() throws Exception {
                return importService.importFile(file, type, userId);
            }
        };

        task.setOnSucceeded(e -> {
            setBusy(false);
            show(task.getValue());
        });
        task.setOnFailed(e -> {
            setBusy(false);
            task.getException().printStackTrace();
            resultLabel.setStyle("-fx-text-fill: #c0392b;");
            resultLabel.setText("Erreur : " + task.getException().getMessage());
        });

        Thread thread = new Thread(task, "import-thread");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onBack() throws Exception {
        Navigator.show(backButton, "dashboard.fxml", "Mini-SIEM - Tableau de bord");
    }

    private void show(SandboxResult r) {
        if (r.isSuccess()) {
            resultLabel.setStyle("-fx-text-fill: #1e8449;");
            resultLabel.setText("Analyse réussie : " + r.linesRead() + " lignes lues, "
                    + r.linesRejected() + " rejetées, " + r.entries().size() + " entrées valides ("
                    + r.durationMs() + " ms).\nSHA-256 : " + r.sha256());
        } else {
            resultLabel.setStyle("-fx-text-fill: #c0392b;");
            resultLabel.setText("Analyse en échec : " + r.message());
        }
    }

    private void setBusy(boolean busy) {
        progress.setVisible(busy);
        chooseButton.setDisable(busy);
        backButton.setDisable(busy);
        analyzeButton.setDisable(busy || selectedFile == null);
    }
}
