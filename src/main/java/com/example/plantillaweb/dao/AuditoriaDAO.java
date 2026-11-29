package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DAO para el registro de trazabilidad en dbo.auditoria y dbo.historial_estado.
 */
public class AuditoriaDAO {

    private static final Logger LOG = Logger.getLogger(AuditoriaDAO.class.getName());

    /**
     * Registra una operación relevante en dbo.auditoria.
     */
    public void registrar(String tablaAfectada, String accion, Integer idRegistro,
                          String detalle, Integer idUsuario, String ipOrigen) {
        String sql = "INSERT INTO dbo.auditoria (tabla_afectada, accion, id_registro, detalle, id_usuario, ip_origen, fecha) " +
                     "VALUES (?, ?, ?, ?, ?, ?, SYSDATETIME())";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tablaAfectada);
            ps.setString(2, accion);
            if (idRegistro != null && idRegistro > 0) {
                ps.setInt(3, idRegistro);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, detalle);
            if (idUsuario != null && idUsuario > 0) {
                ps.setInt(5, idUsuario);
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setString(6, ipOrigen);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "No se pudo registrar auditoría: {0}", e.getMessage());
        }
    }

    /**
     * Registra un cambio de estado en dbo.historial_estado para una solicitud de matrícula.
     */
    public void registrarHistorialEstado(int idSolicitud, String estadoAnterior, String estadoNuevo,
                                         String motivo, Integer idUsuario) {
        if (idSolicitud <= 0) {
            return;
        }
        String sql = "INSERT INTO dbo.historial_estado (id_solicitud, estado_anterior, estado_nuevo, motivo, id_usuario, fecha) " +
                     "VALUES (?, ?, ?, ?, ?, SYSDATETIME())";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSolicitud);
            if (estadoAnterior != null && !estadoAnterior.isBlank()) {
                ps.setString(2, estadoAnterior);
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setString(3, estadoNuevo);
            if (motivo != null && !motivo.isBlank()) {
                ps.setString(4, motivo);
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            if (idUsuario != null && idUsuario > 0) {
                ps.setInt(5, idUsuario);
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "No se pudo registrar historial_estado: {0}", e.getMessage());
        }
    }
}
