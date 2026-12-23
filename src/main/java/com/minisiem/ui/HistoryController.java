package com.minisiem.ui;

import com.minisiem.dao.SandboxRunDAO;
import com.minisiem.model.SandboxRun;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class HistoryController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML private TableView<SandboxRun> table;
    @FXML private TableColumn<SandboxRun, String> dateCol;
    @FXML private TableColumn<SandboxRun, String> fileCol;
    @FXML private TableColumn<SandboxRun, String> statusCol;
    @FXML private TableColumn<SandboxRun, Number> readCol;
    @FXML private TableColumn<SandboxRun, Number> rejectedCol;
    @FXML private TableColumn<SandboxRun, Number> durationCol;
    @FXML private TableColumn<SandboxRun, String> userCol;
    @FXML private TableColumn<SandboxRun, String> shaCol;
    @FXML private Label infoLabel;
    @FXML private Button backButton;

    @FXML
    private void initialize() {
        dateCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().startedAt().format(FMT)));
        fileCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().fileName()));
        statusCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().status()));
        readCol.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().linesRead()));
        rejectedCol.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().linesRejected()));
        durationCol.setCellValueFactory(c -> new ReadOnlyLongWrapper(c.getValue().durationMs()));
        userCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().username()));
        shaCol.setCellValueFactory(c -> {
            String sha = c.getValue().sha256();
            boolean none = sha.equals(SandboxRunDAO.NO_HASH);
            return new ReadOnlyStringWrapper(none ? "—" : sha.substring(0, 12) + "…");
        });

        Task<List<SandboxRun>> task = new Task<>() {
            @Override
            protected List<SandboxRun> call() throws Exception {
                return new SandboxRunDAO().findRecent(200);
            }
        };
        task.setOnSucceeded(e -> {
            table.setItems(FXCollections.observableArrayList(task.getValue()));
            infoLabel.setText(task.getValue().size() + " analyse(s) affichée(s) (200 dernières au maximum).");
        });
        task.setOnFailed(e -> {
            task.getException().printStackTrace();
            infoLabel.setText("Impossible de charger l'historique (base de données ?).");
        });
        Thread thread = new Thread(task, "history-thread");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onBack() throws Exception {
        Navigator.show(backButton, "dashboard.fxml", "Mini-SIEM - Tableau de bord");
    }
}
