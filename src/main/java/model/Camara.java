package model;

import excepciones.ValidacionException;
import java.util.List;

public class Camara extends EquipoAudiovisual implements ICalibrable {

    public static final List<String> RESOLUCIONES = List.of("FullHD", "4K", "8K");
    public static final List<String> SENSORES = List.of("APS-C", "FullFrame");

    private String resolucion;
    private String sensor;

    public Camara(String codigo, String marca, String modelo, int diasArriendo,
                  int valorComercial, Cliente cliente, String resolucion, String sensor)
            throws ValidacionException {
        super(codigo, marca, modelo, diasArriendo, valorComercial, cliente);
        setResolucion(resolucion);
        setSensor(sensor);
    }

    public String getResolucion() { return resolucion; }
    public String getSensor() { return sensor; }

    public void setResolucion(String resolucion) throws ValidacionException {
        verificarEditable();
        if (resolucion == null || !RESOLUCIONES.contains(resolucion)) {
            throw new ValidacionException("La resolución debe ser FullHD, 4K u 8K.");
        }
        this.resolucion = resolucion;
    }

    public void setSensor(String sensor) throws ValidacionException {
        verificarEditable();
        if (sensor == null || !SENSORES.contains(sensor)) {
            throw new ValidacionException("El sensor debe ser APS-C o FullFrame.");
        }
        this.sensor = sensor;
    }

    @Override
    public String getCategoria() { return "CM"; }

    @Override
    public int calcularValor() {
        int porDia = 25000;
        if (resolucion.equals("8K")) {
            porDia += 10000;
        }
        return porDia * getDiasArriendo();
    }

    @Override
    public String verificarCalibracionTecnica() {
        return "Cámara " + getCodigo() + ": sensor " + sensor + " limpio y enfoque calibrado.";
    }
}