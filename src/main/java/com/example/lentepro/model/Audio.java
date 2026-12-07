package com.example.lentepro.model;

public class Audio extends EquipoAudiovisual implements ICalibrable {

    public static final String TIPO = "Audio";
    public static final String CATEGORIA = "AU";
    public static final double TARIFA_DIARIA = 10_000;
    public static final double RECARGO_DIARIO_INALAMBRICO = 3_500;

    // atributos
    private TipoMicrofono tipoMicrofono;
    private Conectividad conectividad;

    // constructor
    public Audio(String codigoInventario, Cliente cliente, String marca, String modelo,
                 int diasArriendo, int valorComercial, TipoMicrofono tipoMicrofono, Conectividad conectividad) {
        super(codigoInventario, CATEGORIA, cliente, marca, modelo, diasArriendo, valorComercial);
        setTipoMicrofono(tipoMicrofono);
        setConectividad(conectividad);
    }

    // Getters and setters
    public TipoMicrofono getTipoMicrofono() {
        return tipoMicrofono;
    }

    public void setTipoMicrofono(TipoMicrofono tipoMicrofono) {
        if (tipoMicrofono == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de micrófono (solapa, cañón o condensador).");
        }
        this.tipoMicrofono = tipoMicrofono;
    }

    public Conectividad getConectividad() {
        return conectividad;
    }

    public void setConectividad(Conectividad conectividad) {
        if (conectividad == null) {
            throw new IllegalArgumentException("Debe seleccionar la conectividad (cableado o inalámbrico).");
        }
        this.conectividad = conectividad;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return "Micrófono " + tipoMicrofono + " · " + conectividad;
    }

    //tarifa
    private double tarifaDiaria() {
        return TARIFA_DIARIA + (conectividad == Conectividad.INALAMBRICO ? RECARGO_DIARIO_INALAMBRICO : 0);
    }

    @Override
    public double calcularMontoTotal() {
        return getDiasArriendo() * tarifaDiaria();
    }

    @Override
    public String verificarCalibracionTecnica() {
        String puntoConectividad = conectividad == Conectividad.INALAMBRICO
                ? "• Enlace inalámbrico: emparejamiento, alcance y baterías del transmisor y receptor\n"
                : "• Conexión cableada: cable y conectores sin ruido ni cortes\n";
        return "Audio " + getCodigoInventario() + " (" + getMarca() + " " + getModelo() + ")\n"
                + "• Micrófono " + tipoMicrofono + ": prueba de nivel de ganancia y ruido de fondo\n"
                + puntoConectividad
                + "• Cápsula y accesorios (espuma, soporte) en buen estado";
    }

    @Override
    public String mostrarDatos() {
        return "Tipo: " + TIPO + "\n" + datosComunes()
                + "Tipo de micrófono: " + tipoMicrofono + "\n"
                + "Conectividad: " + conectividad + "\n"
                + "Calibración previa a la entrega: requerida\n"
                + "Tarifa diaria: " + pesos(tarifaDiaria())
                + (conectividad == Conectividad.INALAMBRICO ? " (incluye recargo inalámbrico de " + pesos(RECARGO_DIARIO_INALAMBRICO) + ")" : "") + "\n"
                + "Monto total: " + pesos(calcularMontoTotal());
    }
}
