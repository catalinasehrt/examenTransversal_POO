package model;

public enum Conectividad {
    CABLEADO("cableado"), INALAMBRICO("inalámbrico");

    private final String texto;
    Conectividad(String texto) { this.texto = texto; }

    @Override
    public String toString() { return texto; }
}