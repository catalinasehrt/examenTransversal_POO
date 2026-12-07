package com.example.lentepro.model;

public enum Conectividad {
    CABLEADO("Cableado"),
    INALAMBRICO("Inalámbrico");

    private final String etiqueta;

    Conectividad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
