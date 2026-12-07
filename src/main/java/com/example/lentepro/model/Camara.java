package com.example.lentepro.model;


public class Camara extends EquipoAudiovisual implements ICalibrable {

    public static final String TIPO = "Cámara";
    public static final String CATEGORIA = "CM";
    public static final double TARIFA_DIARIA = 25_000;
    public static final double RECARGO_DIARIO_8K = 10_000;

    // atributos
    private ResolucionCamara resolucion;
    private TipoSensor sensor;

    // constructor
    public Camara(String codigoInventario, Cliente cliente, String marca, String modelo,
                  int diasArriendo, int valorComercial, ResolucionCamara resolucion, TipoSensor sensor) {
        super(codigoInventario, CATEGORIA, cliente, marca, modelo, diasArriendo, valorComercial);
        setResolucion(resolucion);
        setSensor(sensor);
    }

    // Getters and setters
    public ResolucionCamara getResolucion() {
        return resolucion;
    }

    public void setResolucion(ResolucionCamara resolucion) {
        if (resolucion == null) {
            throw new IllegalArgumentException("Debe seleccionar la resolución máxima (FullHD, 4K u 8K).");
        }
        this.resolucion = resolucion;
    }

    public TipoSensor getSensor() {
        return sensor;
    }

    public void setSensor(TipoSensor sensor) {
        if (sensor == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de sensor (APS-C o FullFrame).");
        }
        this.sensor = sensor;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return resolucion + " · " + sensor;
    }

 //Tarifa
    private double tarifaDiaria() {
        return TARIFA_DIARIA + (resolucion == ResolucionCamara.UHD_8K ? RECARGO_DIARIO_8K : 0);
    }

    @Override
    public double calcularMontoTotal() {
        return getDiasArriendo() * tarifaDiaria();
    }

    @Override
    public String verificarCalibracionTecnica() {
        return "Cámara " + getCodigoInventario() + " (" + getMarca() + " " + getModelo() + ")\n"
                + "• Sensor " + sensor + ": limpieza y balance de blancos\n"
                + "• Resolución " + resolucion + ": grabación de prueba sin píxeles muertos\n"
                + "• Enfoque, exposición, baterías y tarjetas de memoria";
    }

    @Override
    public String mostrarDatos() {
        return "Tipo: " + TIPO + "\n" + datosComunes()
                + "Resolución máxima: " + resolucion + "\n"
                + "Tipo de sensor: " + sensor + "\n"
                + "Calibración previa a la entrega: requerida\n"
                + "Tarifa diaria: " + pesos(tarifaDiaria())
                + (resolucion == ResolucionCamara.UHD_8K ? " (incluye recargo 8K de " + pesos(RECARGO_DIARIO_8K) + ")" : "") + "\n"
                + "Monto total: " + pesos(calcularMontoTotal());
    }
}
