package com.example.lentepro.model;

public enum TipoSensor {
    APS_C("APS-C"),
    FULL_FRAME("FullFrame");

    private final String etiqueta;

    TipoSensor(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
