package model;

import excepciones.ValidacionException;
import java.util.List;

public abstract class EquipoAudiovisual {

    public static final List<String> ESTADOS =
            List.of("Reservado", "Entregado", "Devuelto", "Cerrado");

    private final String codigo;
    private String marca;
    private String modelo;
    private int diasArriendo;
    private int valorComercial;
    private String estado;
    private Cliente cliente;

    protected EquipoAudiovisual(String codigo, String marca, String modelo,
                                int diasArriendo, int valorComercial, Cliente cliente)
            throws ValidacionException {
        if (codigo == null || !codigo.matches("EQ-" + getCategoria() + "\\d{3}")) {
            throw new ValidacionException(
                    "El código debe tener el formato EQ-" + getCategoria() + "000 (tres dígitos).");
        }
        this.codigo = codigo;
        this.estado = ESTADOS.get(0);
        setMarca(marca);
        setModelo(modelo);
        setDiasArriendo(diasArriendo);
        setValorComercial(valorComercial);
        setCliente(cliente);
    }

    public abstract String getCategoria();
    public abstract int calcularValor();

    public String getCodigo() { return codigo; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public int getDiasArriendo() { return diasArriendo; }
    public int getValorComercial() { return valorComercial; }
    public String getEstado() { return estado; }
    public Cliente getCliente() { return cliente; }

    public void setMarca(String marca) throws ValidacionException {
        verificarEditable();
        if (marca == null || marca.trim().isEmpty()) {
            throw new ValidacionException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public void setModelo(String modelo) throws ValidacionException {
        verificarEditable();
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public void setDiasArriendo(int dias) throws ValidacionException {
        verificarEditable();
        if (dias < 1 || dias > 30) {
            throw new ValidacionException("Los días de arriendo deben estar entre 1 y 30.");
        }
        this.diasArriendo = dias;
    }

    public void setValorComercial(int valor) throws ValidacionException {
        verificarEditable();
        if (valor < 50000 || valor > 15000000) {
            throw new ValidacionException("El valor comercial debe estar entre $50.000 y $15.000.000.");
        }
        this.valorComercial = valor;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        verificarEditable();
        if (cliente == null) {
            throw new ValidacionException("Debe asociar un cliente al equipo.");
        }
        this.cliente = cliente;
    }

    // Regla R1: solo se avanza al siguiente estado, en orden
    public void avanzarEstado() throws ValidacionException {
        int posicion = ESTADOS.indexOf(estado);
        if (posicion == ESTADOS.size() - 1) {
            throw new ValidacionException("El equipo ya está en el último estado (Cerrado).");
        }
        estado = ESTADOS.get(posicion + 1);
    }

    // Se usa solo al leer el equipo desde la base de datos
    public void cargarEstado(String estado) throws ValidacionException {
        if (!ESTADOS.contains(estado)) {
            throw new ValidacionException("Estado no válido: " + estado);
        }
        this.estado = estado;
    }

    public boolean estaCerrado() {
        return "Cerrado".equals(estado);
    }

    // Regla R1: un equipo Cerrado no se puede modificar
    protected void verificarEditable() throws ValidacionException {
        if (estaCerrado()) {
            throw new ValidacionException("Un equipo Cerrado no puede modificarse ni eliminarse.");
        }
    }
}