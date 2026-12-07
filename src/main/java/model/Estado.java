package model;

public enum Estado {
    RESERVADO("Reservado"), ENTREGADO("Entregado"),
    DEVUELTO("Devuelto"), CERRADO("Cerrado");

    private final String texto;

    Estado(String texto) { this.texto = texto; }

    public boolean esUltimo() { return this == CERRADO; }

    public Estado siguiente() { return values()[ordinal() + 1]; }

    @Override
    public String toString() { return texto; }
}