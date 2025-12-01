module org.example.vandrik_opgaven {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.vandrik_opgaven to javafx.fxml;
    exports org.example.vandrik_opgaven;
}