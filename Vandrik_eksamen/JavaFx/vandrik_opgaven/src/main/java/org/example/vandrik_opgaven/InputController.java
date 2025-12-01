package org.example.vandrik_opgaven;

import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Pos;

public class InputController {

    // Priser for forskellige flaskestørrelser - OPDATERET
    private final double PRIS_025L_DK = 3.0;
    private final double PRIS_050L_DK = 5.0;
    private final double PRIS_100L_DK = 8.0;
    private final double PRIS_150L_DK = 13.0;

    private final double PRIS_025L_EU = 2.5;
    private final double PRIS_050L_EU = 4.2;
    private final double PRIS_100L_EU = 6.8;
    private final double PRIS_150L_EU = 11.0;

    // Data der skal sendes til resultat siden
    public static class PantData {
        public String storrelse;
        public int antal;
        public boolean erEU;
        public double totalPris;
    }

    public static PantData aktueltPantData = new PantData();

    // UI-elementer
    @FXML
    private VBox flaskerContainer;

    @FXML
    private TextField antalFlaskerTextField;

    @FXML
    private RadioButton dkRadioButton;

    @FXML
    private RadioButton euRadioButton;

    @FXML
    private Button beregnKnap;

    @FXML
    private Label valgtStorrelseLabel;

    private String valgtStorrelse = "Ikke valgt en storrelse i nu";

    // Arrays for flaskedata
    private String[] beskrivelser = {"Lille", "Standard", "Stor", "Meget stor"};
    private double[] heights = {35.0, 50.0, 65.0, 80.0};
    private String[] farver = {"#FFD60A", "#32D74B", "#083141", "#FF375F"};

    @FXML
    public void initialize() {
        opretFlaskebuttons();
        opdaterValgtStorrelse();

        // Saet standard kundetype
        dkRadioButton.setSelected(true);
        aktueltPantData.erEU = false;

        // Tilfoej event handler til knappen
        beregnKnap.setOnAction(event -> {
            if(validerInput()) {
                beregnOgVisResultat();
            }
        });

        // Tilfoej CSS klasser til elementerne
        beregnKnap.getStyleClass().add("calculate-button");
        antalFlaskerTextField.getStyleClass().add("quantity-textfield");

        // Aendre kundetype
        dkRadioButton.setOnAction(e -> {
            aktueltPantData.erEU = false;
            opdaterValgtStorrelse(); // Opdater visning med korrekt valuta
        });
        euRadioButton.setOnAction(e -> {
            aktueltPantData.erEU = true;
            opdaterValgtStorrelse(); // Opdater visning med korrekt valuta
        });

        // Tilføj listener for skærmstørrelsesændringer
        flaskerContainer.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.widthProperty().addListener((obs2, oldWidth, newWidth) -> {
                    opdaterResponsiveLayout(newWidth.doubleValue());
                });
                // Initial opdatering
                opdaterResponsiveLayout(newScene.getWidth());
            }
        });
    }

    private void opretFlaskebuttons() {
        flaskerContainer.getChildren().clear();

        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getStyleClass().add("bottles-main-container");

        HBox bottlesRow = new HBox(20);
        bottlesRow.setAlignment(Pos.CENTER);
        bottlesRow.getStyleClass().add("bottles-row");
        bottlesRow.setFillHeight(true);

        String[] storrelser = {"0.25L", "0.5L", "1.0L", "1.5L"};

        for (int i = 0; i < storrelser.length; i++) {
            VBox flaskButton = createFlaskButton(storrelser[i], beskrivelser[i], heights[i], farver[i]);
            bottlesRow.getChildren().add(flaskButton);
        }

        mainContainer.getChildren().add(bottlesRow);
        flaskerContainer.getChildren().add(mainContainer);
    }

    private void opdaterResponsiveLayout(double skaermBredde) {
        if (flaskerContainer.getChildren().isEmpty()) return;

        Node mainContainer = flaskerContainer.getChildren().getFirst();
        if (mainContainer instanceof VBox vbox) {
            // Fjern alle responsive klasser først
            vbox.getStyleClass().removeAll("mobile-layout", "tablet-layout", "desktop-layout", "large-desktop-layout");

            // Tilføj korrekt responsive klasse baseret på skærmbredde
            if (skaermBredde >= 1920) {
                vbox.getStyleClass().add("large-desktop-layout");
                konverterTilEnRaekke(30, 180, 150);
            } else if (skaermBredde >= 1440) {
                vbox.getStyleClass().add("desktop-layout");
                konverterTilEnRaekke(25, 160, 140);
            } else if (skaermBredde >= 1024) {
                vbox.getStyleClass().add("tablet-layout");
                konverterTilEnRaekke(20, 140, 130);
            } else if (skaermBredde >= 768) {
                vbox.getStyleClass().add("tablet-layout");
                konverterTilEnRaekke(15, 130, 120);
            } else {
                vbox.getStyleClass().add("mobile-layout");
                konverterTilToRaekker();
            }
        }
    }

    private void konverterTilEnRaekke(double spacing, double bredde, double hoejde) {
        if (flaskerContainer.getChildren().isEmpty()) return;

        Node mainContainer = flaskerContainer.getChildren().getFirst();
        if (mainContainer instanceof VBox vbox) {
            // Tjek om vi allerede har det rigtige layout
            if (vbox.getChildren().size() == 1) {
                Node rowNode = vbox.getChildren().getFirst();
                if (rowNode instanceof HBox bottlesRow) {
                    bottlesRow.setSpacing(spacing);
                    for (Node buttonNode : bottlesRow.getChildren()) {
                        if (buttonNode instanceof VBox flaskButton) {
                            flaskButton.setPrefSize(bredde, hoejde);
                        }
                    }
                }
            } else {
                // Genopbyg layout med én række
                flaskerContainer.getChildren().clear();

                VBox newMainContainer = new VBox(20);
                newMainContainer.setAlignment(Pos.CENTER);
                newMainContainer.getStyleClass().add("bottles-main-container");

                // Tilføj den korrekte responsive klasse
                double skaermBredde = flaskerContainer.getScene() != null ? flaskerContainer.getScene().getWidth() : 1024;
                if (skaermBredde >= 1920) {
                    newMainContainer.getStyleClass().add("large-desktop-layout");
                } else if (skaermBredde >= 1440) {
                    newMainContainer.getStyleClass().add("desktop-layout");
                } else {
                    newMainContainer.getStyleClass().add("tablet-layout");
                }

                HBox bottlesRow = new HBox(spacing);
                bottlesRow.setAlignment(Pos.CENTER);
                bottlesRow.getStyleClass().add("bottles-row");

                String[] storrelser = {"0.25L", "0.5L", "1.0L", "1.5L"};

                for (int i = 0; i < storrelser.length; i++) {
                    VBox flaskButton = createFlaskButton(storrelser[i], beskrivelser[i], heights[i], farver[i]);
                    flaskButton.setPrefSize(bredde, hoejde);
                    bottlesRow.getChildren().add(flaskButton);
                }

                newMainContainer.getChildren().add(bottlesRow);
                flaskerContainer.getChildren().add(newMainContainer);

                // Opdater valgte flasker efter layoutændring
                opdaterAlleFlaskebuttons();
            }
        }
    }

    private void konverterTilToRaekker() {
        flaskerContainer.getChildren().clear();

        VBox mainContainer = new VBox(15);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getStyleClass().add("bottles-main-container");
        mainContainer.getStyleClass().add("mobile-layout");

        // Forste raekke
        HBox firstRow = new HBox(12);
        firstRow.setAlignment(Pos.CENTER);
        firstRow.getStyleClass().add("bottles-row");

        // Anden raekke
        HBox secondRow = new HBox(12);
        secondRow.setAlignment(Pos.CENTER);
        secondRow.getStyleClass().add("bottles-row");

        String[] storrelser = {"0.25L", "0.5L", "1.0L", "1.5L"};

        for (int i = 0; i < storrelser.length; i++) {
            VBox flaskButton = createFlaskButton(storrelser[i], beskrivelser[i], heights[i] * 0.85, farver[i]); // Lidt mindre for mobile
            flaskButton.setPrefSize(120, 110);

            if (i < 2) {
                firstRow.getChildren().add(flaskButton);
            } else {
                secondRow.getChildren().add(flaskButton);
            }
        }

        mainContainer.getChildren().addAll(firstRow, secondRow);
        flaskerContainer.getChildren().add(mainContainer);

        // Opdater valgte flasker efter layoutaendring
        opdaterAlleFlaskebuttons();
    }

    private VBox createFlaskButton(String storrelse, String beskrivelse, double height, String farve) {
        VBox container = new VBox(8);
        container.setAlignment(Pos.CENTER);
        container.getStyleClass().add("bottle-button");
        container.setPrefSize(140, 120);
        container.setCursor(Cursor.HAND);

        // Flaskegrafik - forbedret visuelt
        Rectangle flaske = new Rectangle(35, height);
        flaske.setFill(Color.web(farve));
        flaske.setArcWidth(10);
        flaske.setArcHeight(10);
        flaske.getStyleClass().add("bottle-body");

        Rectangle hals = new Rectangle(14, 18);
        hals.setFill(Color.web(farve));
        hals.setArcWidth(5);
        hals.setArcHeight(5);
        hals.getStyleClass().add("bottle-neck");

        VBox flaskeVisual = new VBox(-5);
        flaskeVisual.setAlignment(Pos.TOP_CENTER);
        flaskeVisual.getStyleClass().add("bottle-visual");
        flaskeVisual.getChildren().addAll(hals, flaske);

        Label storrelseLabel = new Label(storrelse);
        storrelseLabel.getStyleClass().add("bottle-size-label");

        // Forbedret prisinformation - mere laesevenligt
        double dkPris = getPrisForStorrelse(storrelse, false);
        double euPris = getPrisForStorrelse(storrelse, true);
        String prisInfo = String.format("%s\nDK: %.1f kr\nEU: %.1f €", beskrivelse, dkPris, euPris);

        Label beskrivelseLabel = new Label(prisInfo);
        beskrivelseLabel.getStyleClass().add("bottle-description-label");
        beskrivelseLabel.setWrapText(true);
        beskrivelseLabel.setMaxWidth(100);

        container.getChildren().addAll(flaskeVisual, storrelseLabel, beskrivelseLabel);

        // Forbedret click handler med hover effekt
        container.setOnMouseEntered(e -> {
            if (!container.getStyleClass().contains("bottle-button-selected")) {
                container.setStyle("-fx-border-color: #083141; -fx-border-width: 3px; -fx-background-color: #EBF2F4;");
            }
        });

        container.setOnMouseExited(e -> {
            if (!container.getStyleClass().contains("bottle-button-selected")) {
                container.setStyle("");
            }
        });

        container.setOnMouseClicked(e -> {
            valgtStorrelse = storrelse;
            opdaterValgtStorrelse();
            opdaterAlleFlaskebuttons();
        });

        return container;
    }

    private double getPrisForStorrelse(String storrelse, boolean erEU) {
        return switch (storrelse) {
            case "0.25L" -> erEU ? PRIS_025L_EU : PRIS_025L_DK;
            case "0.5L" -> erEU ? PRIS_050L_EU : PRIS_050L_DK;
            case "1.0L" -> erEU ? PRIS_100L_EU : PRIS_100L_DK;
            case "1.5L" -> erEU ? PRIS_150L_EU : PRIS_150L_DK;
            default -> 0;
        };
    }

    private void opdaterAlleFlaskebuttons() {
        if (flaskerContainer.getChildren().isEmpty()) return;

        Node mainContainer = flaskerContainer.getChildren().getFirst();
        if (mainContainer instanceof VBox vbox) {
            for (Node rowNode : vbox.getChildren()) {
                if (rowNode instanceof HBox row) {
                    for (Node buttonNode : row.getChildren()) {
                        if (buttonNode instanceof VBox button) {
                            opdaterFlaskebuttonStyling(button);
                        }
                    }
                }
            }
        }
    }

    private void opdaterFlaskebuttonStyling(VBox button) {
        // Find storrelseslabelen (anden node i VBox)
        if (button.getChildren().size() > 1) {
            Node labelNode = button.getChildren().get(1);
            if (labelNode instanceof Label label) {
                String buttonStorrelse = label.getText();

                if (buttonStorrelse.equals(valgtStorrelse)) {
                    button.getStyleClass().removeAll("bottle-button");
                    button.getStyleClass().add("bottle-button-selected");
                    label.getStyleClass().removeAll("bottle-size-label");
                    label.getStyleClass().add("bottle-size-label-selected");
                    // Opdater også beskrivelseslabel
                    opdaterBeskrivelseslabelStyling(button, true);
                    button.setStyle("-fx-border-color: #083141; -fx-border-width: 3px; -fx-background-color: #EBF2F4;");
                } else {
                    button.getStyleClass().removeAll("bottle-button-selected");
                    button.getStyleClass().add("bottle-button");
                    label.getStyleClass().removeAll("bottle-size-label-selected");
                    label.getStyleClass().add("bottle-size-label");
                    // Opdater også beskrivelseslabel
                    opdaterBeskrivelseslabelStyling(button, false);
                    button.setStyle("");
                }
            }
        }
    }

    private void opdaterBeskrivelseslabelStyling(VBox button, boolean erValgt) {
        if (button.getChildren().size() > 2) {
            Node descNode = button.getChildren().get(2);
            if (descNode instanceof Label descLabel) {
                if (erValgt) {
                    descLabel.getStyleClass().removeAll("bottle-description-label");
                    descLabel.getStyleClass().add("bottle-description-label-selected");
                } else {
                    descLabel.getStyleClass().removeAll("bottle-description-label-selected");
                    descLabel.getStyleClass().add("bottle-description-label");
                }
            }
        }
    }

    private void opdaterValgtStorrelse() {
        if (!valgtStorrelse.equals("Ikke valgt en storrelse i nu")) {
            double pris = getPrisForStorrelse(valgtStorrelse, aktueltPantData.erEU);
            String valuta = aktueltPantData.erEU ? "€" : "kr";
            valgtStorrelseLabel.setText(String.format("Valgt: %s (%.1f %s per stk)", valgtStorrelse, pris, valuta));
        } else {
            valgtStorrelseLabel.setText("Valgt: " + valgtStorrelse);
        }
    }

    private boolean validerInput() {
        try {
            int antal = Integer.parseInt(antalFlaskerTextField.getText());
            if (antal <= 0) {
                visFejl("Antal skal være storre end 0!");
                return false;
            }
            if (antal > 999) {
                visFejl("Maks 999 flasker af gangen!");
                return false;
            }
            if (valgtStorrelse.equals("Ikke valgt en storrelse i nu")) {
                visFejl("Vaeglg venligst en flaskestorrelse!");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            visFejl("Indtast venligst et gyldigt antal!");
            return false;
        }
    }

    private void visFejl(String fejlBesked) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fejl");
        alert.setHeaderText(null);
        alert.setContentText(fejlBesked);
        alert.showAndWait();
    }

    private void beregnOgVisResultat() {
        try {
            // Gem data
            aktueltPantData.storrelse = valgtStorrelse;
            aktueltPantData.antal = Integer.parseInt(antalFlaskerTextField.getText());

            // Beregn pris med korrekte priser
            double prisPerFlaske = getPrisForStorrelse(valgtStorrelse, aktueltPantData.erEU);
            aktueltPantData.totalPris = prisPerFlaske * aktueltPantData.antal;

            // Skift til resultat side
            PantApplication.visResultatSide();

        } catch (Exception e) {
            visFejl("Der opstod en fejl: " + e.getMessage());
        }
    }
}