package com.minisiem.ui;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Switches the content of the current window to another FXML screen. */
public final class Navigator {
    private Navigator() { }

    public static void show(Node anyNodeOfCurrentScreen, String fxmlName, String title) throws IOException {
        Stage stage = (Stage) anyNodeOfCurrentScreen.getScene().getWindow();
        Parent root = FXMLLoader.load(Navigator.class.getResource("/com/minisiem/ui/" + fxmlName));
        stage.setScene(new Scene(root, 800, 520));
        stage.setTitle(title);
    }
}
