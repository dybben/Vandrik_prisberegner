package org.example.vandrik_opgaven;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PantApplication extends Application {

    private static Stage stage;
    private static final double MIN_WIDTH = 320;   // iPhone 4 width
    private static final double MIN_HEIGHT = 480;  // iPhone 4 height
    private static final double MAX_WIDTH = 1920;  // Desktop width
    private static final double MAX_HEIGHT = 1080; // Desktop height
    private static final double PREF_WIDTH = 768; // tablet width
    private static final double PREF_HEIGHT = 1024; // tablet height

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;

        visInputSide();

        stage.setTitle("Vandriks Prisberegner");
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setMaxWidth(MAX_WIDTH);
        stage.setMaxHeight(MAX_HEIGHT);

        // Start med tablet  størrelse
        stage.setWidth(PREF_WIDTH);
        stage.setHeight(PREF_HEIGHT);
        stage.setResizable(true); // Tillad nu resizing

        stage.show();
    }

    public static void visInputSide() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(PantApplication.class.getResource("input-side.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), PREF_WIDTH, PREF_HEIGHT);

        // Tilføj KUN input-CSS til input-siden
        tilfoejInputCSS(scene);

        stage.setScene(scene);
    }

    public static void visResultatSide() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(PantApplication.class.getResource("resultat-side.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), PREF_WIDTH, PREF_HEIGHT);

        // Tilføj KUN resultat-CSS til resultat-siden
        tilfoejResultatCSS(scene);

        stage.setScene(scene);
    }

    private static void tilfoejInputCSS(Scene scene) {
        String cssPath = PantApplication.class.getResource("style-input.css").toExternalForm();
        scene.getStylesheets().clear(); // Fjern eventuelle tidligere styles
        scene.getStylesheets().add(cssPath);
    }

    private static void tilfoejResultatCSS(Scene scene) {
        String cssPath = PantApplication.class.getResource("style-result.css").toExternalForm();
        scene.getStylesheets().clear(); // Fjern eventuelle tidligere styles
        scene.getStylesheets().add(cssPath);
    }

    public static void main(String[] args) {
        System.out.println("Starter Vandriks Prisberegner applikation...");
        Application.launch();
    }
}