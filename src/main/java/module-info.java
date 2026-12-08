module com.example.lentepro {
    requires javafx.controls;
    requires javafx.fxml;

    // Permite utilizar JDBC
    requires java.sql;

    // Controlador JDBC de MySQL: NO se declara aquí. Maven/IntelliJ dejan el conector
    // en el classpath y DriverManager lo encuentra solo.

    // Permisos para JavaFX
    opens com.example.lentepro to javafx.fxml;
    opens com.example.lentepro.controller to javafx.fxml;
    opens com.example.lentepro.model to javafx.base;
    exports com.example.lentepro;
    }