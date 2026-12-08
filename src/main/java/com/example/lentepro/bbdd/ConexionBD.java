package com.example.lentepro.bbdd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/test?useSSL=false";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";

    private ConexionBD() {

    }

    /** Entrega una conexión abierta. Quien la usa debe cerrarla (try-with-resources). */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}