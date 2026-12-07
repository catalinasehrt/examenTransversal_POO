package model;

public enum TipoMicrofono {
    SOLAPA("solapa"), CANON("cañón"), CONDENSADOR("condensador");

    private final String texto;
    TipoMicrofono(String texto) { this.texto = texto; }

    @Override
    public String toString() { return texto; }
}