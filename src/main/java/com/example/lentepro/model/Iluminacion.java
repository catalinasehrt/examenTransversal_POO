package com.example.lentepro.model;


public class Iluminacion extends EquipoAudiovisual {

    public static final String TIPO = "Iluminación";
    public static final String CATEGORIA = "IL";
    public static final int MIN_POTENCIA = 50;
    public static final int MAX_POTENCIA = 1200;
    public static final double TARIFA_DIARIA = 12_000;
    public static final double RECARGO_DIARIO_BICOLOR = 4_000;

    // atributos
    private int potenciaWatts;
    private TemperaturaColor temperaturaColor;

    // constructor
    public Iluminacion(String codigoInventario, Cliente cliente, String marca, String modelo,
                       int diasArriendo, int valorComercial, int potenciaWatts, TemperaturaColor temperaturaColor) {
        super(codigoInventario, CATEGORIA, cliente, marca, modelo, diasArriendo, valorComercial);
        setPotenciaWatts(potenciaWatts);
        setTemperaturaColor(temperaturaColor);
    }

    // Getters and setters
    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        this.potenciaWatts = Validaciones.rango(potenciaWatts, MIN_POTENCIA, MAX_POTENCIA,
                "La potencia debe estar entre 50 y 1.200 W.");
    }

    public TemperaturaColor getTemperaturaColor() {
        return temperaturaColor;
    }

    public void setTemperaturaColor(TemperaturaColor temperaturaColor) {
        if (temperaturaColor == null) {
            throw new IllegalArgumentException("Debe seleccionar la temperatura de color (fija o bicolor).");
        }
        this.temperaturaColor = temperaturaColor;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return potenciaWatts + " W · " + temperaturaColor;
    }

  //tarifa
    private double tarifaDiaria() {
        return TARIFA_DIARIA + (temperaturaColor == TemperaturaColor.BICOLOR ? RECARGO_DIARIO_BICOLOR : 0);
    }

    @Override
    public double calcularMontoTotal() {
        return getDiasArriendo() * tarifaDiaria();
    }

    @Override
    public String mostrarDatos() {
        return "Tipo: " + TIPO + "\n" + datosComunes()
                + "Potencia: " + potenciaWatts + " W\n"
                + "Temperatura de color: " + temperaturaColor + "\n"
                + "Calibración previa a la entrega: no aplica\n"
                + "Tarifa diaria: " + pesos(tarifaDiaria())
                + (temperaturaColor == TemperaturaColor.BICOLOR ? " (incluye recargo bicolor de " + pesos(RECARGO_DIARIO_BICOLOR) + ")" : "") + "\n"
                + "Monto total: " + pesos(calcularMontoTotal());
    }
}
