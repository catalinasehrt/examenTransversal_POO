package com.example.lentepro.controller;

import com.example.lentepro.bbdd.PersistenciaException;
import com.example.lentepro.dao.ClienteDAO;
import com.example.lentepro.dao.ClienteDAOImpl;
import com.example.lentepro.model.CategoriaCliente;
import com.example.lentepro.model.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

/** Controlador del mantenedor de clientes. No contiene SQL: usa la interfaz ClienteDAO. */
public class ClientesController {

    private final ClienteDAO dao = new ClienteDAOImpl();

    private static final String ESTILO_ERROR = "-fx-border-color: #ff5252; -fx-border-width: 2;";
    private static final String CSS = "/com/example/lentepro/view/lentepro.css";

    @FXML
    private TextField txtRut, txtNombreRazonSocial, txtTelefono;

    @FXML
    private ComboBox<CategoriaCliente> cmbCategoria;

    @FXML
    private Button btnCrear, btnEditar, btnEliminar, btnLimpiar;

    @FXML
    private Label lblMensaje;

    @FXML
    private TableView<Cliente> tblClientes;

    @FXML
    private TableColumn<Cliente, Integer> colId;

    @FXML
    private TableColumn<Cliente, String> colRut, colNombreRazonSocial, colTelefono;

    @FXML
    private TableColumn<Cliente, CategoriaCliente> colCategoria;

    // Metodo Inicializador
    @FXML
    public void initialize() {
        cmbCategoria.getItems().addAll(CategoriaCliente.values());

        // Configurar columnas del TableView
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombreRazonSocial.setCellValueFactory(new PropertyValueFactory<>("nombreRazonSocial"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        tblClientes.setPlaceholder(new Label("No hay clientes registrados."));

        // Al seleccionar una fila, sus datos pasan al formulario
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        // Asignar metodo a los botones
        btnCrear.setOnAction(event -> guardarCliente());
        btnEditar.setOnAction(event -> modificarCliente());
        btnEliminar.setOnAction(event -> eliminarCliente());
        btnLimpiar.setOnAction(event -> limpiarCampos());

        limpiarCampos();
        // Cargar clientes desde MySQL
        listarClientes();
    }

    // ------------------------------------------------------------------ CRUD

    private void listarClientes() {
        try {
            ObservableList<Cliente> lista = FXCollections.observableArrayList(dao.obtenerTodos());
            tblClientes.setItems(lista);
        } catch (PersistenciaException e) {
            tblClientes.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void guardarCliente() {
        if (!validarFormulario()) {
            return;
        }
        if (tblClientes.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un cliente seleccionado: use EDITAR, o LIMPIAR para registrar uno nuevo.");
            return;
        }
        try {
            Cliente cliente = crearDesdeFormulario();
            dao.insertar(cliente);          // 1° INSERT en MySQL (el RUT repetido lo rechaza el UNIQUE)
            listarClientes();               // 2° se vuelve a leer la tabla
            limpiarCampos();
            mostrarExito(cliente + " registrado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            marcarDuplicado(e.getMessage());
            mostrarError(e.getMessage());
        }
    }

    private void modificarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el cliente que desea editar.");
            return;
        }
        if (!validarFormulario()) {
            return;
        }
        try {
            Cliente cliente = crearDesdeFormulario();
            cliente.setId(seleccionado.getId());   // mismo id = misma fila en MySQL
            dao.actualizar(cliente);
            listarClientes();
            limpiarCampos();
            mostrarExito(cliente + " actualizado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            marcarDuplicado(e.getMessage());
            mostrarError(e.getMessage());
        }
    }

    private void eliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el cliente que desea eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.getDialogPane().getStylesheets().add(getClass().getResource(CSS).toExternalForm());
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar a " + seleccionado + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getId());
            listarClientes();
            limpiarCampos();
            mostrarExito(seleccionado + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ apoyo

    private Cliente crearDesdeFormulario() {
        return new Cliente(txtRut.getText(), txtNombreRazonSocial.getText(), txtTelefono.getText(),
                cmbCategoria.getValue());
    }

    private void cargarEnFormulario(Cliente cliente) {
        limpiarErrores();
        txtRut.setText(cliente.getRut());
        txtNombreRazonSocial.setText(cliente.getNombreRazonSocial());
        txtTelefono.setText(cliente.getTelefono());
        cmbCategoria.setValue(cliente.getCategoria());
        mostrarInfo("Editando a " + cliente + ". Modifique los datos y presione EDITAR.");
    }

    /** Revisa el formulario EN ORDEN. Al primer error marca el campo en rojo y retorna false. */
    private boolean validarFormulario() {
        limpiarErrores();
        if (txtRut.getText().isBlank()) {
            return error(txtRut, "RUT: es un campo obligatorio.");
        }
        if (!txtRut.getText().trim().matches("\\d{7,8}-[\\dkK]")) {
            return error(txtRut, "RUT: use el formato 12345678-9 (sin puntos, con guion).");
        }
        if (txtNombreRazonSocial.getText().isBlank()) {
            return error(txtNombreRazonSocial, "Nombre o razón social: es un campo obligatorio.");
        }
        if (txtTelefono.getText().isBlank()) {
            return error(txtTelefono, "Teléfono: es un campo obligatorio.");
        }
        if (!txtTelefono.getText().trim().matches("\\d{9}")) {
            return error(txtTelefono, "Teléfono: debe tener exactamente 9 dígitos.");
        }
        if (cmbCategoria.getValue() == null) {
            return error(cmbCategoria, "Categoría: seleccione estudiante, independiente o empresa.");
        }
        return true;
    }

    private boolean error(Control campo, String mensaje) {
        campo.setStyle(ESTILO_ERROR);
        mostrarError(mensaje);
        campo.requestFocus();
        return false;
    }

    /** Si la base de datos rechazó el RUT por repetido, se marca el campo en rojo. */
    private void marcarDuplicado(String mensaje) {
        if (mensaje != null && mensaje.startsWith("Ya existe")) {
            txtRut.setStyle(ESTILO_ERROR);
        }
    }

    private void limpiarErrores() {
        for (Control campo : new Control[]{txtRut, txtNombreRazonSocial, txtTelefono, cmbCategoria}) {
            campo.setStyle("");
        }
    }

    private void limpiarCampos() {
        tblClientes.getSelectionModel().clearSelection();
        limpiarErrores();
        txtRut.clear();
        txtNombreRazonSocial.clear();
        txtTelefono.clear();
        cmbCategoria.setValue(null);
        mostrarInfo("Formulario listo para registrar un cliente nuevo.");
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "msg-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "msg-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "msg-error");
    }

    private void mostrarMensaje(String mensaje, String clase) {
        lblMensaje.getStyleClass().removeAll("msg-exito", "msg-info", "msg-error");
        lblMensaje.getStyleClass().add(clase);
        lblMensaje.setText(mensaje);
    }
}