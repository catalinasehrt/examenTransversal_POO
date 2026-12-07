package model;

public enum TemperaturaColor {
    FIJA("fija"), BICOLOR("bicolor");

    private final String texto;
    TemperaturaColor(String texto) { this.texto = texto; }

    @Override
    public String toString() { return texto; }
}