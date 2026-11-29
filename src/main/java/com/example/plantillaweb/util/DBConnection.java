package com.example.plantillaweb.util;

import com.example.plantillaweb.config.Conexion;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Adaptador de compatibilidad para DAOs que utilizan DBConnection.
 * Delega al pool centralizado y seguro de {@link Conexion}.
 */
public class DBConnection {

    private DBConnection() {
        // Clase de utilidad: no instanciar
    }

    public static Connection getConnection() throws SQLException {
        return Conexion.getConnection();
    }
}
