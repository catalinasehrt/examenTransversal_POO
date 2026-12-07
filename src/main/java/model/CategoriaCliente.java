package model;

public enum CategoriaCliente {
    ESTUDIANTE("estudiante"), INDEPENDIENTE("independiente"), EMPRESA("empresa");

    private final String texto;
    CategoriaCliente(String texto) { this.texto = texto; }

    @Override
    public String toString() { return texto; }
}