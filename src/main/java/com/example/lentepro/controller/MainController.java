package com.example.lentepro.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

import java.io.IOException;


public class MainController {

    @FXML
    private MenuItem itemAdministrarClientes;

    @FXML
    private MenuItem itemAdministrarEquipos;

    @FXML
    private MenuItem itemCerrarSesion;

    @FXML
    public void initialize() {
        // Asociar las opciones del menú con sus métodos
        itemAdministrarClientes.setOnAction(event ->
                abrirVentana("/com/example/lentepro/view/clientes-view.fxml",
                        "LentePro — Administración de clientes"));
        itemAdministrarEquipos.setOnAction(event ->
                abrirVentana("/com/example/lentepro/view/equipos-view.fxml",
                        "LentePro — Administración de equipos y arriendos"));
        itemCerrarSesion.setOnAction(event -> cerrarSesion());
    }

    private void abrirVentana(String rutaFxml, String titulo) {
        try {
            // Cargar la ventana
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();

            // Crear la nueva ventana
            Stage ventana = new Stage();
            ventana.setTitle(titulo);
            ventana.setScene(new Scene(root));

            // Mostrar la ventana
            ventana.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cerrarSesion() {
        Platform.exit();
    }
}