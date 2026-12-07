package com.example.lentepro.model;

public enum TemperaturaColor {
    FIJA("Fija"),
    BICOLOR("Bicolor");

    private final String etiqueta;

    TemperaturaColor(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
