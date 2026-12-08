package com.example.lentepro.model;

import java.util.regex.Pattern;

/** Validaciones compartidas por las clases del modelo. Lanzan IllegalArgumentException con el motivo. */
final class Validaciones {

    private static final Pattern FORMATO_CODIGO = Pattern.compile("^EQ-(CM|IL|AU)\\d{3}$");
    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-[\\dK]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");

    private Validaciones() {
    }

    static String textoObligatorio(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    /**
     * Código de inventario: EQ- + categoría (CM, IL o AU) + 3 dígitos (ej: EQ-CM412).
     *
     * @param categoria categoría que corresponde al tipo de equipo (CM = cámara, IL = iluminación, AU = audio)
     */
    static String codigoInventario(String valor, String categoria) {
        String v = textoObligatorio(valor, "El código de inventario no puede estar vacío.").toUpperCase();
        String ejemplo = "EQ-" + categoria + "412";
        if (!FORMATO_CODIGO.matcher(v).matches()) {
            throw new IllegalArgumentException(
                    "El código debe ser EQ- seguido de la categoría (CM, IL o AU) y 3 dígitos (ej: " + ejemplo + ").");
        }
        if (!v.startsWith("EQ-" + categoria)) {
            throw new IllegalArgumentException(
                    "El código de este tipo de equipo debe usar la categoría " + categoria + " (ej: " + ejemplo + ").");
        }
        return v;
    }

    /** Teléfono de exactamente 9 dígitos. */
    static String telefono(String valor) {
        String v = textoObligatorio(valor, "El teléfono no puede estar vacío.");
        if (!TELEFONO.matcher(v).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        return v;
    }

    /** RUT sin puntos y con guion (ej: 12345678-9). La "K" se guarda en mayúscula. */
    static String rut(String valor) {
        String v = textoObligatorio(valor, "El RUT no puede estar vacío.").toUpperCase();
        if (!RUT.matcher(v).matches()) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        return v;
    }

    /** Entero dentro de un rango inclusivo. */
    static int rango(int valor, int minimo, int maximo, String mensaje) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor;
    }
}