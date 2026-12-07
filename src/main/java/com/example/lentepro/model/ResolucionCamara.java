package com.example.lentepro.model;

public enum ResolucionCamara {
    FULL_HD("FullHD"),
    UHD_4K("4K"),
    UHD_8K("8K");

    private final String etiqueta;

    ResolucionCamara(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
