package com.example.lentepro.model;

import java.util.Objects;

public class Cliente {

    // atributos
    private int id;
    private String rut;
    private String nombreRazonSocial;
    private String telefono;
    private CategoriaCliente categoria;

    // constructor
    public Cliente(String rut, String nombreRazonSocial, String telefono, CategoriaCliente categoria) {
        setRut(rut);
        setNombreRazonSocial(nombreRazonSocial);
        setTelefono(telefono);
        setCategoria(categoria);
    }

    // Getters and setters

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    /** @param id identificador asignado por la base de datos (no negativo). */
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = Validaciones.rut(rut);
    }

    public String getNombreRazonSocial() {
        return nombreRazonSocial;
    }

    public void setNombreRazonSocial(String nombreRazonSocial) {
        this.nombreRazonSocial = Validaciones.textoObligatorio(nombreRazonSocial,
                "El nombre o razón social no puede estar vacío.");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validaciones.telefono(telefono);
    }

    public CategoriaCliente getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaCliente categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("Debe seleccionar la categoría del cliente.");
        }
        this.categoria = categoria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente otro)) return false;
        return rut.equals(otro.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreRazonSocial + " (" + rut + ")";
    }
}
