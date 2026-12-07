package com.example.lentepro.model;

public enum TipoMicrofono {
    SOLAPA("Solapa"),
    CANON("Cañón"),
    CONDENSADOR("Condensador");

    private final String etiqueta;

    TipoMicrofono(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
