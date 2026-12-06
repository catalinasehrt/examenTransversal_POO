package model;

import excepciones.ValidacionException;
import java.util.List;

public class Iluminacion extends EquipoAudiovisual {

    public static final List<String> TEMPERATURAS = List.of("fija", "bicolor");

    private int potenciaWatts;
    private String temperaturaColor;

    public Iluminacion(String codigo, String marca, String modelo, int diasArriendo,
                       int valorComercial, Cliente cliente, int potenciaWatts,
                       String temperaturaColor) throws ValidacionException {
        super(codigo, marca, modelo, diasArriendo, valorComercial, cliente);
        setPotenciaWatts(potenciaWatts);
        setTemperaturaColor(temperaturaColor);
    }

    public int getPotenciaWatts() { return potenciaWatts; }
    public String getTemperaturaColor() { return temperaturaColor; }

    public void setPotenciaWatts(int potenciaWatts) throws ValidacionException {
        verificarEditable();
        if (potenciaWatts < 50 || potenciaWatts > 1200) {
            throw new ValidacionException("La potencia debe estar entre 50 y 1.200 W.");
        }
        this.potenciaWatts = potenciaWatts;
    }

    public void setTemperaturaColor(String temperaturaColor) throws ValidacionException {
        verificarEditable();
        if (temperaturaColor == null || !TEMPERATURAS.contains(temperaturaColor)) {
            throw new ValidacionException("La temperatura de color debe ser fija o bicolor.");
        }
        this.temperaturaColor = temperaturaColor;
    }

    @Override
    public String getCategoria() { return "IL"; }

    @Override
    public int calcularValor() {
        int porDia = 12000;
        if (temperaturaColor.equals("bicolor")) {
            porDia += 4000;
        }
        return porDia * getDiasArriendo();
    }
}