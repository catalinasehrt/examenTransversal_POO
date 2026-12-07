package com.example.lentepro.controller;

import com.example.lentepro.bbdd.PersistenciaException;
import com.example.lentepro.dao.ClienteDAO;
import com.example.lentepro.dao.ClienteDAOImpl;
import com.example.lentepro.dao.EquipoDAO;
import com.example.lentepro.dao.EquipoDAOImpl;
import com.example.lentepro.model.Audio;
import com.example.lentepro.model.Camara;
import com.example.lentepro.model.Cliente;
import com.example.lentepro.model.Conectividad;
import com.example.lentepro.model.EquipoAudiovisual;
import com.example.lentepro.model.EstadoArriendo;
import com.example.lentepro.model.ICalibrable;
import com.example.lentepro.model.Iluminacion;
import com.example.lentepro.model.ResolucionCamara;
import com.example.lentepro.model.TemperaturaColor;
import com.example.lentepro.model.TipoMicrofono;
import com.example.lentepro.model.TipoSensor;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

/** Controlador del mantenedor de equipos y arriendos. No contiene SQL: usa las interfaces DAO. */
public class EquiposController {

    private final EquipoDAO dao = new EquipoDAOImpl();
    private final ClienteDAO clienteDao = new ClienteDAOImpl();

    private static final String ESTILO_ERROR = "-fx-border-color: #ff5252; -fx-border-width: 2;";
    private static final String CSS = "/com/example/lentepro/view/lentepro.css";
    private static final String[] CLASES_ESTADO = {
            "estado-reservado", "estado-entregado", "estado-devuelto", "estado-cerrado"};

    // --- Datos comunes ---
    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private ComboBox<EstadoArriendo> cmbEstado;

    @FXML
    private TextField txtCodigo, txtMarca, txtModelo, txtValorComercial;

    @FXML
    private Spinner<Integer> spnDias;

    // --- Datos propios de Cámara ---
    @FXML
    private ComboBox<ResolucionCamara> cmbResolucion;

    @FXML
    private ComboBox<TipoSensor> cmbSensor;

    // --- Datos propios de Iluminación ---
    @FXML
    private TextField txtPotencia;

    @FXML
    private ComboBox<TemperaturaColor> cmbTemperatura;

    // --- Datos propios de Audio ---
    @FXML
    private ComboBox<TipoMicrofono> cmbMicrofono;

    @FXML
    private ComboBox<Conectividad> cmbConectividad;

    // --- Botones, mensajes y tabla ---
    @FXML
    private Button btnCrear, btnEditar, btnEliminar, btnLimpiar, btnAvanzar, btnDetalle;

    @FXML
    private Label lblMensaje;

    @FXML
    private TableView<EquipoAudiovisual> tblEquipos;

    @FXML
    private TableColumn<EquipoAudiovisual, Integer> colId, colDias;

    @FXML
    private TableColumn<EquipoAudiovisual, String> colCodigo, colTipo, colMarca, colModelo, colCliente,
            colDetalle, colMonto;

    @FXML
    private TableColumn<EquipoAudiovisual, EstadoArriendo> colEstado;

    // Metodo Inicializador
    @FXML
    public void initialize() {
        // Cargar ComboBox; al cambiar el tipo se habilitan solo sus campos
        cmbTipo.getItems().addAll(Camara.TIPO, Iluminacion.TIPO, Audio.TIPO);
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> habilitarSegunTipo());
        cmbEstado.getItems().addAll(EstadoArriendo.values());
        cmbResolucion.getItems().addAll(ResolucionCamara.values());
        cmbSensor.getItems().addAll(TipoSensor.values());
        cmbTemperatura.getItems().addAll(TemperaturaColor.values());
        cmbMicrofono.getItems().addAll(TipoMicrofono.values());
        cmbConectividad.getItems().addAll(Conectividad.values());

        // Configurar Spinner: mínimo, máximo y valor inicial
        spnDias.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                EquipoAudiovisual.MIN_DIAS, EquipoAudiovisual.MAX_DIAS, 1));

        // El estado solo cambia con AVANZAR ESTADO (regla R1): nunca se elige a mano
        cmbEstado.setDisable(true);

        // Configurar columnas del TableView
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoInventario"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colCliente.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCliente().getNombreRazonSocial()));
        colDetalle.setCellValueFactory(new PropertyValueFactory<>("detalle"));
        colDias.setCellValueFactory(new PropertyValueFactory<>("diasArriendo"));
        // El monto es un cálculo (no un atributo): se muestra con formato $xx.xxx
        colMonto.setCellValueFactory(c -> new SimpleStringProperty(
                EquipoAudiovisual.pesos(c.getValue().calcularMontoTotal())));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tblEquipos.setPlaceholder(new Label("No hay equipos registrados."));

        // Cada fila se pinta según el estado del arriendo (ver lentepro.css)
        tblEquipos.setRowFactory(tabla -> new TableRow<EquipoAudiovisual>() {
            @Override
            protected void updateItem(EquipoAudiovisual item, boolean vacia) {
                super.updateItem(item, vacia);
                getStyleClass().removeAll(CLASES_ESTADO);
                if (!vacia && item != null) {
                    getStyleClass().add("estado-" + item.getEstado().name().toLowerCase());
                }
            }
        });

        // Al seleccionar una fila, sus datos pasan al formulario
        tblEquipos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        // Asignar metodo a los botones
        btnCrear.setOnAction(event -> guardarEquipo());
        btnEditar.setOnAction(event -> modificarEquipo());
        btnEliminar.setOnAction(event -> eliminarEquipo());
        btnAvanzar.setOnAction(event -> avanzarEstado());
        btnDetalle.setOnAction(event -> verDetalle());
        btnLimpiar.setOnAction(event -> limpiarCampos());

        cargarClientes();
        limpiarCampos();
        // Cargar equipos desde MySQL
        listarEquipos();
    }

    // ------------------------------------------------------------------ CRUD

    private void listarEquipos() {
        try {
            ObservableList<EquipoAudiovisual> lista = FXCollections.observableArrayList(dao.obtenerTodos());
            tblEquipos.setItems(lista);
        } catch (PersistenciaException e) {
            tblEquipos.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void guardarEquipo() {
        if (!validarFormulario()) {
            return;
        }
        if (tblEquipos.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un equipo seleccionado: use EDITAR, o LIMPIAR para registrar uno nuevo.");
            return;
        }
        try {
            EquipoAudiovisual equipo = crearDesdeFormulario();
            dao.insertar(equipo);           // 1° INSERT en MySQL (el código repetido lo rechaza el UNIQUE)
            listarEquipos();                // 2° se vuelve a leer la tabla
            limpiarCampos();
            mostrarExito(equipo.getTipo() + " " + equipo.getCodigoInventario() + " registrado en estado Reservado. "
                    + "Monto total: " + EquipoAudiovisual.pesos(equipo.calcularMontoTotal()) + ".");
        } catch (PersistenciaException | IllegalArgumentException e) {
            marcarDuplicado(e.getMessage());
            mostrarError(e.getMessage());
        }
    }

    private void modificarEquipo() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el equipo que desea editar.");
            return;
        }
        if (seleccionado.isCerrado()) {        // R1
            mostrarError(EquipoAudiovisual.MENSAJE_CERRADO);
            return;
        }
        if (!validarFormulario()) {
            return;
        }
        try {
            EquipoAudiovisual equipo = crearDesdeFormulario();
            equipo.setId(seleccionado.getId());                // mismo id = misma fila en MySQL
            equipo.setEstado(seleccionado.getEstado());        // el estado solo cambia con AVANZAR ESTADO
            dao.actualizar(equipo);
            listarEquipos();
            limpiarCampos();
            mostrarExito(equipo.getCodigoInventario() + " actualizado correctamente. Monto total: "
                    + EquipoAudiovisual.pesos(equipo.calcularMontoTotal()) + ".");
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarEquipo() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el equipo que desea eliminar.");
            return;
        }
        if (seleccionado.isCerrado()) {        // R1
            mostrarError(EquipoAudiovisual.MENSAJE_CERRADO);
            return;
        }
        if (!confirmar("Confirmar eliminación",
                "¿Desea eliminar el equipo " + seleccionado.getCodigoInventario() + "?",
                seleccionado.getTipo() + " arrendado por " + seleccionado.getCliente().getNombreRazonSocial())) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getId());
            listarEquipos();
            limpiarCampos();
            mostrarExito("Equipo " + seleccionado.getCodigoInventario() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            listarEquipos();
            mostrarError(e.getMessage());
        }
    }

    /**
     * Regla R1: avanza un solo paso (Reservado → Entregado → Devuelto → Cerrado).
     * Antes de entregar, los equipos ICalibrable (Cámara y Audio) muestran su verificación técnica.
     */
    private void avanzarEstado() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el equipo cuyo estado desea avanzar.");
            return;
        }
        if (seleccionado.isCerrado()) {
            mostrarError(EquipoAudiovisual.MENSAJE_CERRADO);
            return;
        }

        EstadoArriendo actual = seleccionado.getEstado();
        EstadoArriendo siguiente = actual.siguiente();
        String codigo = seleccionado.getCodigoInventario();

        boolean confirmado;
        switch (actual) {
            case RESERVADO -> {
                // C3: comportamiento común de la interfaz ICalibrable (polimorfismo)
                if (seleccionado instanceof ICalibrable calibrable) {
                    confirmado = confirmar("Calibración técnica previa a la entrega",
                            "Verifique la calibración antes de entregar " + codigo,
                            calibrable.verificarCalibracionTecnica()
                                    + "\n\n¿La calibración es conforme? Se registrará como Entregado.");
                } else {
                    confirmado = confirmar("Entrega al cliente", "¿Entregar " + codigo + " al cliente?",
                            seleccionado.getTipo() + " (no requiere calibración). Se registrará como Entregado.");
                }
            }
            case ENTREGADO -> confirmado = confirmar("Devolución",
                    "¿El cliente devolvió " + codigo + "?", "Se registrará como Devuelto.");
            default -> confirmado = confirmar("Cierre del arriendo",
                    "¿Cerrar el arriendo de " + codigo + "?",
                    "Confirme que se realizó la revisión técnica y el pago de "
                            + EquipoAudiovisual.pesos(seleccionado.calcularMontoTotal()) + ".\n"
                            + "Un equipo Cerrado ya no puede modificarse ni eliminarse.");
        }
        if (!confirmado) {
            return;
        }

        try {
            seleccionado.avanzarEstado();
            dao.actualizar(seleccionado);
            listarEquipos();
            limpiarCampos();
            mostrarExito(codigo + ": " + actual + " → " + siguiente + ".");
        } catch (PersistenciaException | IllegalStateException e) {
            listarEquipos(); // se vuelve a leer para no mostrar un estado que no se guardó
            mostrarError(e.getMessage());
        }
    }

    /** Muestra los datos del equipo y el cálculo del monto total. */
    private void verDetalle() {
        EquipoAudiovisual seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el equipo que desea ver.");
            return;
        }
        Alert detalle = new Alert(Alert.AlertType.INFORMATION);
        detalle.getDialogPane().getStylesheets().add(getClass().getResource(CSS).toExternalForm());
        detalle.setTitle("Detalle del equipo");
        detalle.setHeaderText(seleccionado.getTipo() + " — " + seleccionado.getCodigoInventario());
        detalle.setContentText(seleccionado.mostrarDatos());
        detalle.showAndWait();
    }

    // ------------------------------------------------------------------ apoyo

    private boolean confirmar(String titulo, String encabezado, String contenido) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.getDialogPane().getStylesheets().add(getClass().getResource(CSS).toExternalForm());
        confirmacion.setTitle(titulo);
        confirmacion.setHeaderText(encabezado);
        confirmacion.setContentText(contenido);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    /** Carga los clientes en el ComboBox del formulario. */
    private void cargarClientes() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteDao.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError("Error al leer los clientes: " + e.getMessage());
        }
    }

    /** Crea una Camara, una Iluminacion o un Audio según el tipo elegido (herencia). */
    private EquipoAudiovisual crearDesdeFormulario() {
        String codigo = txtCodigo.getText();
        Cliente cliente = cmbCliente.getValue();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int dias = spnDias.getValue();
        int valor = Integer.parseInt(txtValorComercial.getText().trim());

        EquipoAudiovisual equipo;
        if (Camara.TIPO.equals(cmbTipo.getValue())) {
            equipo = new Camara(codigo, cliente, marca, modelo, dias, valor,
                    cmbResolucion.getValue(), cmbSensor.getValue());
        } else if (Iluminacion.TIPO.equals(cmbTipo.getValue())) {
            equipo = new Iluminacion(codigo, cliente, marca, modelo, dias, valor,
                    Integer.parseInt(txtPotencia.getText().trim()), cmbTemperatura.getValue());
        } else {
            equipo = new Audio(codigo, cliente, marca, modelo, dias, valor,
                    cmbMicrofono.getValue(), cmbConectividad.getValue());
        }
        equipo.setEstado(cmbEstado.getValue());
        return equipo;
    }

    private void cargarEnFormulario(EquipoAudiovisual equipo) {
        limpiarErrores();
        cmbTipo.setValue(equipo.getTipo());
        cmbCliente.setValue(equipo.getCliente());
        txtCodigo.setText(equipo.getCodigoInventario());
        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        spnDias.getValueFactory().setValue(equipo.getDiasArriendo());
        txtValorComercial.setText(String.valueOf(equipo.getValorComercial()));
        cmbEstado.setValue(equipo.getEstado());
        if (equipo instanceof Camara camara) {
            cmbResolucion.setValue(camara.getResolucion());
            cmbSensor.setValue(camara.getSensor());
        } else if (equipo instanceof Iluminacion iluminacion) {
            txtPotencia.setText(String.valueOf(iluminacion.getPotenciaWatts()));
            cmbTemperatura.setValue(iluminacion.getTemperaturaColor());
        } else if (equipo instanceof Audio audio) {
            cmbMicrofono.setValue(audio.getTipoMicrofono());
            cmbConectividad.setValue(audio.getConectividad());
        }
        // Al editar no se cambian el tipo, el cliente ni el código
        cmbTipo.setDisable(true);
        cmbCliente.setDisable(true);
        txtCodigo.setDisable(true);

        // R1: un equipo Cerrado queda solo de lectura
        boolean cerrado = equipo.isCerrado();
        btnEditar.setDisable(cerrado);
        btnEliminar.setDisable(cerrado);
        btnAvanzar.setDisable(cerrado);
        if (cerrado) {
            mostrarInfo(equipo.getCodigoInventario() + " está Cerrado: solo puede consultarse (DETALLE).");
        } else {
            mostrarInfo("Editando " + equipo.getCodigoInventario() + ". Modifique los datos y presione EDITAR, "
                    + "o AVANZAR ESTADO para pasar a " + equipo.getEstado().siguiente() + ".");
        }
    }

    /** Habilita solo los campos que corresponden al tipo elegido. */
    private void habilitarSegunTipo() {
        boolean esCamara = Camara.TIPO.equals(cmbTipo.getValue());
        boolean esIluminacion = Iluminacion.TIPO.equals(cmbTipo.getValue());
        boolean esAudio = Audio.TIPO.equals(cmbTipo.getValue());
        cmbResolucion.setDisable(!esCamara);
        cmbSensor.setDisable(!esCamara);
        txtPotencia.setDisable(!esIluminacion);
        cmbTemperatura.setDisable(!esIluminacion);
        cmbMicrofono.setDisable(!esAudio);
        cmbConectividad.setDisable(!esAudio);
    }

    /** Categoría del código de inventario que corresponde al tipo elegido. */
    private String categoriaDelTipo(String tipo) {
        if (Camara.TIPO.equals(tipo)) {
            return Camara.CATEGORIA;
        }
        if (Iluminacion.TIPO.equals(tipo)) {
            return Iluminacion.CATEGORIA;
        }
        return Audio.CATEGORIA;
    }

    /** Revisa el formulario EN ORDEN. Al primer error marca el campo en rojo y retorna false. */
    private boolean validarFormulario() {
        limpiarErrores();
        if (cmbTipo.getValue() == null) {
            return error(cmbTipo, "Tipo: seleccione Cámara, Iluminación o Audio.");
        }
        if (cmbCliente.getValue() == null) {
            return error(cmbCliente, "Cliente: seleccione un cliente.");
        }
        if (txtCodigo.getText().isBlank()) {
            return error(txtCodigo, "Código de inventario: es un campo obligatorio.");
        }
        String categoria = categoriaDelTipo(cmbTipo.getValue());
        if (!txtCodigo.getText().trim().toUpperCase().matches("EQ-" + categoria + "\\d{3}")) {
            return error(txtCodigo, "Código de inventario: " + cmbTipo.getValue() + " usa EQ-" + categoria
                    + " seguido de 3 dígitos (ej: EQ-" + categoria + "412).");
        }
        if (txtMarca.getText().isBlank()) {
            return error(txtMarca, "Marca: es un campo obligatorio.");
        }
        if (txtModelo.getText().isBlank()) {
            return error(txtModelo, "Modelo: es un campo obligatorio.");
        }
        if (txtValorComercial.getText().isBlank()) {
            return error(txtValorComercial, "Valor comercial: es un campo obligatorio.");
        }
        if (!txtValorComercial.getText().trim().matches("\\d{1,9}")) {
            return error(txtValorComercial, "Valor comercial: ingrese solo números, sin puntos ni signo $.");
        }
        int valor = Integer.parseInt(txtValorComercial.getText().trim());
        if (valor < EquipoAudiovisual.MIN_VALOR_COMERCIAL || valor > EquipoAudiovisual.MAX_VALOR_COMERCIAL) {
            return error(txtValorComercial, "Valor comercial: debe estar entre $50.000 y $15.000.000.");
        }

        if (Camara.TIPO.equals(cmbTipo.getValue())) {
            if (cmbResolucion.getValue() == null) {
                return error(cmbResolucion, "Resolución: seleccione FullHD, 4K u 8K.");
            }
            if (cmbSensor.getValue() == null) {
                return error(cmbSensor, "Sensor: seleccione APS-C o FullFrame.");
            }
        } else if (Iluminacion.TIPO.equals(cmbTipo.getValue())) {
            if (txtPotencia.getText().isBlank()) {
                return error(txtPotencia, "Potencia: es un campo obligatorio.");
            }
            if (!txtPotencia.getText().trim().matches("\\d{1,4}")) {
                return error(txtPotencia, "Potencia: ingrese solo números (watts).");
            }
            int potencia = Integer.parseInt(txtPotencia.getText().trim());
            if (potencia < Iluminacion.MIN_POTENCIA || potencia > Iluminacion.MAX_POTENCIA) {
                return error(txtPotencia, "Potencia: debe estar entre 50 y 1.200 W.");
            }
            if (cmbTemperatura.getValue() == null) {
                return error(cmbTemperatura, "Temperatura de color: seleccione fija o bicolor.");
            }
        } else {
            if (cmbMicrofono.getValue() == null) {
                return error(cmbMicrofono, "Micrófono: seleccione solapa, cañón o condensador.");
            }
            if (cmbConectividad.getValue() == null) {
                return error(cmbConectividad, "Conectividad: seleccione cableado o inalámbrico.");
            }
        }
        return true;
    }

    private boolean error(Control campo, String mensaje) {
        campo.setStyle(ESTILO_ERROR);
        mostrarError(mensaje);
        campo.requestFocus();
        return false;
    }

    /** Si la base de datos rechazó el código por repetido, se marca el campo en rojo. */
    private void marcarDuplicado(String mensaje) {
        if (mensaje != null && mensaje.startsWith("Ya existe")) {
            txtCodigo.setStyle(ESTILO_ERROR);
        }
    }

    private void limpiarErrores() {
        for (Control campo : new Control[]{cmbTipo, cmbCliente, txtCodigo, txtMarca, txtModelo, txtValorComercial,
                cmbResolucion, cmbSensor, txtPotencia, cmbTemperatura, cmbMicrofono, cmbConectividad}) {
            campo.setStyle("");
        }
    }

    private void limpiarCampos() {
        tblEquipos.getSelectionModel().clearSelection();
        limpiarErrores();
        cmbTipo.setDisable(false);
        cmbCliente.setDisable(false);
        txtCodigo.setDisable(false);
        btnEditar.setDisable(false);
        btnEliminar.setDisable(false);
        btnAvanzar.setDisable(false);
        cmbTipo.setValue(null);
        cmbCliente.setValue(null);
        txtCodigo.clear();
        txtMarca.clear();
        txtModelo.clear();
        spnDias.getValueFactory().setValue(1);
        txtValorComercial.clear();
        // Todo equipo nuevo queda Reservado (el combo está siempre deshabilitado)
        cmbEstado.setValue(EstadoArriendo.RESERVADO);
        cmbResolucion.setValue(null);
        cmbSensor.setValue(null);
        txtPotencia.clear();
        cmbTemperatura.setValue(null);
        cmbMicrofono.setValue(null);
        cmbConectividad.setValue(null);
        habilitarSegunTipo();
        mostrarInfo("Formulario listo para registrar un equipo nuevo.");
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