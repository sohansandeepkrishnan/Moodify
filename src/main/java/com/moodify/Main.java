package com.moodify;

import com.moodify.util.DatabaseSetup; // <--- NEW IMPORT
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // CRITICAL FIX: Run the database setup immediately when the app starts.
        // This ensures the SONGS table and initial data exist.
        DatabaseSetup.main(new String[]{});

        // --- 1. Load FXML (Check for NULL to prevent crash) ---
        URL fxmlLocation = getClass().getResource("/com/moodify/view/moodify.fxml");
        if (fxmlLocation == null) {
            System.err.println("FATAL: Cannot find FXML resource: /com/moodify/view/moodify.fxml");
            throw new IOException("FXML resource not found. Check path and capitalization.");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);

        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        // --- 2. Load CSS (Prevents the NullPointerException error) ---
        URL cssLocation = getClass().getResource("/com/moodify/view/moodify.css");
        if (cssLocation == null) {
            System.err.println("WARNING: Cannot find CSS resource: /com/moodify/view/moodify.css");
        } else {
            // If the CSS is found, apply it.
            scene.getStylesheets().add(cssLocation.toExternalForm());
        }

        stage.setTitle("Moodify 🎵");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}