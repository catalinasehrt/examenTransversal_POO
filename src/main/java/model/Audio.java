package model;

import excepciones.ValidacionException;
import java.util.List;

public class Audio extends EquipoAudiovisual implements ICalibrable {

    public static final List<String> MICROFONOS = List.of("solapa", "cañón", "condensador");
    public static final List<String> CONECTIVIDADES = List.of("cableado", "inalámbrico");

    private String tipoMicrofono;
    private String conectividad;

    public Audio(String codigo, String marca, String modelo, int diasArriendo,
                 int valorComercial, Cliente cliente, String tipoMicrofono,
                 String conectividad) throws ValidacionException {
        super(codigo, marca, modelo, diasArriendo, valorComercial, cliente);
        setTipoMicrofono(tipoMicrofono);
        setConectividad(conectividad);
    }

    public String getTipoMicrofono() { return tipoMicrofono; }
    public String getConectividad() { return conectividad; }

    public void setTipoMicrofono(String tipoMicrofono) throws ValidacionException {
        verificarEditable();
        if (tipoMicrofono == null || !MICROFONOS.contains(tipoMicrofono)) {
            throw new ValidacionException("El micrófono debe ser solapa, cañón o condensador.");
        }
        this.tipoMicrofono = tipoMicrofono;
    }

    public void setConectividad(String conectividad) throws ValidacionException {
        verificarEditable();
        if (conectividad == null || !CONECTIVIDADES.contains(conectividad)) {
            throw new ValidacionException("La conectividad debe ser cableado o inalámbrico.");
        }
        this.conectividad = conectividad;
    }

    @Override
    public String getCategoria() { return "AU"; }

    @Override
    public int calcularValor() {
        int porDia = 10000;
        if (conectividad.equals("inalámbrico")) {
            porDia += 3500;
        }
        return porDia * getDiasArriendo();
    }

    @Override
    public String verificarCalibracionTecnica() {
        return "Audio " + getCodigo() + ": micrófono " + tipoMicrofono + " con nivel de señal verificado.";
    }
}