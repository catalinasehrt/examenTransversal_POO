module com.example.lentepro {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.lentepro to javafx.fxml;
    exports com.example.lentepro;
}