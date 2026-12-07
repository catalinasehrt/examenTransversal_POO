package model;

public enum Resolucion {
    FULL_HD("FullHD"), K4("4K"), K8("8K");

    private final String texto;
    Resolucion(String texto) { this.texto = texto; }

    @Override
    public String toString() { return texto; }
}