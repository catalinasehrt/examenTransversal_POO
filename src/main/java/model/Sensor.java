package model;

public enum Sensor {
    APS_C("APS-C"), FULL_FRAME("FullFrame");

    private final String texto;
    Sensor(String texto) { this.texto = texto; }

    @Override
    public String toString() { return texto; }
}