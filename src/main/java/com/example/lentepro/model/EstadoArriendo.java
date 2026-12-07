package com.example.lentepro.model;

public enum EstadoArriendo {
    RESERVADO(1, "Reservado"),
    ENTREGADO(2, "Entregado"),
    DEVUELTO(3, "Devuelto"),
    CERRADO(4, "Cerrado");

    private final int id;
    private final String etiqueta;

    EstadoArriendo(int id, String etiqueta) {
        this.id = id;
        this.etiqueta = etiqueta;
    }

    public int getId() {
        return id;
    }

    public EstadoArriendo siguiente() {
        if (this == CERRADO) {
            throw new IllegalStateException("El equipo está Cerrado: no existe un estado posterior.");
        }
        return values()[ordinal() + 1];
    }

    public static EstadoArriendo desdeId(int id) {
        for (EstadoArriendo e : values()) {
            if (e.id == id) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de arriendo desconocido: " + id);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
