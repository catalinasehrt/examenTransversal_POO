package model;

import excepciones.ValidacionException;
import java.util.ArrayList;
import java.util.List;

public class Cliente {

    public static final List<String> CATEGORIAS =
            List.of("estudiante", "independiente", "empresa");

    private final String rut;
    private String nombre;
    private String telefono;
    private String categoria;
    private final List<EquipoAudiovisual> equipos = new ArrayList<>();

    public Cliente(String rut, String nombre, String telefono, String categoria)
            throws ValidacionException {
        if (rut == null || !rut.matches("\\d{7,8}-[\\dkK]")) {
            throw new ValidacionException("El RUT debe tener el formato 12345678-9.");
        }
        this.rut = rut;
        setNombre(nombre);
        setTelefono(telefono);
        setCategoria(categoria);
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCategoria() { return categoria; }
    public List<EquipoAudiovisual> getEquipos() { return new ArrayList<>(equipos); }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre o razón social no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 digitos.");
        }
        this.telefono = telefono;
    }

    public void setCategoria(String categoria) throws ValidacionException {
        if (categoria == null || !CATEGORIAS.contains(categoria)) {
            throw new ValidacionException("La categoría debe ser: estudiante, independiente o empresa.");
        }
        this.categoria = categoria;
    }

    public void agregarEquipo(EquipoAudiovisual equipo) {
        equipos.add(equipo);
    }
}