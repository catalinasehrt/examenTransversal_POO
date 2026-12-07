package com.example.lentepro.model;

public enum CategoriaCliente {
    ESTUDIANTE(1, "Estudiante"),
    INDEPENDIENTE(2, "Independiente"),
    EMPRESA(3, "Empresa");

    private final int id;
    private final String etiqueta;

    CategoriaCliente(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public int getId() {
        return id;
    }

    public static CategoriaCliente desdeId(int id) {
        for (CategoriaCliente c : values()) {
            if (c.id == id) {
                return c;
            }
        }
        throw new IllegalArgumentException("Categoría de cliente desconocida: " + id);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
