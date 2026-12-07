package com.example.lentepro.model;

import java.util.Locale;
public abstract class EquipoAudiovisual {

    public static final int MIN_DIAS = 1;
    public static final int MAX_DIAS = 30;
    public static final int MIN_VALOR_COMERCIAL = 50_000;
    public static final int MAX_VALOR_COMERCIAL = 15_000_000;

    public static final String MENSAJE_CERRADO =
            "El equipo está Cerrado: el registro no puede modificarse ni eliminarse.";

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // atributos
    private int id;
    private final String categoriaCodigo;
    private String codigoInventario;
    private Cliente cliente;
    private String marca;
    private String modelo;
    private int diasArriendo;
    private int valorComercial;
    private EstadoArriendo estado;

    // constructor
    protected EquipoAudiovisual(String codigoInventario, String categoriaCodigo, Cliente cliente,
                                String marca, String modelo, int diasArriendo, int valorComercial) {
        this.categoriaCodigo = categoriaCodigo;
        setCodigoInventario(codigoInventario);
        setCliente(cliente);
        setMarca(marca);
        setModelo(modelo);
        setDiasArriendo(diasArriendo);
        setValorComercial(valorComercial);
        this.estado = EstadoArriendo.RESERVADO;
    }

    // Getters and setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoInventario() {
        return codigoInventario;
    }

    public void setCodigoInventario(String codigoInventario) {
        this.codigoInventario = Validaciones.codigoInventario(codigoInventario, categoriaCodigo);
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }
        this.cliente = cliente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = Validaciones.textoObligatorio(marca, "La marca no puede estar vacía.");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = Validaciones.textoObligatorio(modelo, "El modelo no puede estar vacío.");
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        this.diasArriendo = Validaciones.rango(diasArriendo, MIN_DIAS, MAX_DIAS,
                "Los días de arriendo deben estar entre 1 y 30.");
    }

    public int getValorComercial() {
        return valorComercial;
    }

    public void setValorComercial(int valorComercial) {
        this.valorComercial = Validaciones.rango(valorComercial, MIN_VALOR_COMERCIAL, MAX_VALOR_COMERCIAL,
                "El valor comercial debe estar entre $50.000 y $15.000.000.");
    }

    public EstadoArriendo getEstado() {
        return estado;
    }


    public void setEstado(EstadoArriendo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe indicar el estado del arriendo.");
        }
        this.estado = estado;
    }

    public boolean isCerrado() {
        return estado == EstadoArriendo.CERRADO;
    }

    public void avanzarEstado() {
        if (isCerrado()) {
            throw new IllegalStateException(MENSAJE_CERRADO);
        }
        estado = estado.siguiente();
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract double calcularMontoTotal();

    public abstract String mostrarDatos();

    protected String datosComunes() {
        return "Código de inventario: " + codigoInventario + "\n"
                + "Cliente: " + cliente + " — " + cliente.getCategoria() + "\n"
                + "Marca: " + marca + "\n"
                + "Modelo: " + modelo + "\n"
                + "Días de arriendo: " + diasArriendo + "\n"
                + "Valor comercial referencial: " + pesos(valorComercial) + "\n"
                + "Estado: " + estado + "\n";
    }

    public static String pesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }
}
