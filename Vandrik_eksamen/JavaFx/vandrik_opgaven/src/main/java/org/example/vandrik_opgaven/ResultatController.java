package org.example.vandrik_opgaven;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;

public class ResultatController {

    private final double EUR_RATE = 7.45;

    @FXML
    private Label storrelseLabel;

    @FXML
    private Label antalLabel;

    @FXML
    private Label kundetypeLabel;

    @FXML
    private Label prisLabel;

    @FXML
    private Label valutaLabel;

    @FXML
    private Button tilbageKnap;

    @FXML
    private Button nyBeregningKnap;

    @FXML
    public void initialize() {
        visPantData();

        // Tilføj event handlers
        tilbageKnap.setOnAction(event -> {
            try {
                PantApplication.visInputSide();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        nyBeregningKnap.setOnAction(event -> {
            try {
                PantApplication.visInputSide();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void visPantData() {
        InputController.PantData data = InputController.aktueltPantData;

        if (data != null) {
            // Vis data
            storrelseLabel.setText(data.storrelse);
            antalLabel.setText(data.antal + " stk");
            kundetypeLabel.setText(data.erEU ? "EU Kunde" : "DK Kunde");

            if (data.erEU) {
                // Konverter til EUR
                double prisEUR = data.totalPris / EUR_RATE;
                prisLabel.setText(String.format("%.2f", prisEUR));
                valutaLabel.setText("EUR");
                prisLabel.setStyle("-fx-text-fill: #32D74B; -fx-font-size: 32px; -fx-font-weight: bold;");
            } else {
                // Vis i DKK
                prisLabel.setText(String.format("%.0f", data.totalPris));
                valutaLabel.setText("DKK");
                prisLabel.setStyle("-fx-text-fill: #083141; -fx-font-size: 32px; -fx-font-weight: bold;");
            }
        }
    }

    // Hover effekter til knapperne
    @FXML
    private void onButtonHover() {
        // Tilføj hover effekt hvis nødvendigt
    }

    @FXML
    private void onButtonExit() {
        // Tilføj exit effekt hvis nødvendigt
    }
}