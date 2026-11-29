package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.DocumentoEstudiante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DocumentoDAO {

    private static final Logger LOG = Logger.getLogger(DocumentoDAO.class.getName());

    public int registrarDocumento(DocumentoEstudiante doc) throws SQLException {
        String sql = "INSERT INTO dbo.documento_estudiante " +
                     "(id_estudiante, id_matricula, id_requisito, nombre_requisito, nombre_original, nombre_archivo, " +
                     " ruta_archivo, tipo_mime, tamanio_bytes, estado, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, doc.getIdEstudiante());
            if (doc.getIdMatricula() != null) ps.setInt(2, doc.getIdMatricula());
            else ps.setNull(2, Types.INTEGER);
            if (doc.getIdRequisito() != null) ps.setInt(3, doc.getIdRequisito());
            else ps.setNull(3, Types.INTEGER);
            ps.setString(4, doc.getNombreRequisito());
            ps.setString(5, doc.getNombreOriginal());
            ps.setString(6, doc.getNombreArchivo());
            ps.setString(7, doc.getRutaArchivo());
            ps.setString(8, doc.getTipoMime() != null ? doc.getTipoMime() : "application/octet-stream");
            ps.setLong(9, doc.getTamanioBytes());
            ps.setString(10, doc.getEstado() != null ? doc.getEstado() : "Presentado");
            ps.setString(11, doc.getObservaciones());

            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) {
                if (gk.next()) return gk.getInt(1);
            }
        }
        return 0;
    }

    public List<DocumentoEstudiante> listarPorEstudiante(int idEstudiante) {
        List<DocumentoEstudiante> lista = new ArrayList<>();
        String sql = "SELECT id_documento, id_estudiante, id_matricula, id_requisito, nombre_requisito, " +
                     "nombre_original, nombre_archivo, ruta_archivo, tipo_mime, tamanio_bytes, estado, " +
                     "observaciones, fecha_subida, fecha_revision, id_usuario_reviso " +
                     "FROM dbo.documento_estudiante WHERE id_estudiante = ? ORDER BY id_documento DESC";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DocumentoEstudiante d = new DocumentoEstudiante();
                    d.setIdDocumento(rs.getInt("id_documento"));
                    d.setIdEstudiante(rs.getInt("id_estudiante"));
                    int idM = rs.getInt("id_matricula");
                    if (!rs.wasNull()) d.setIdMatricula(idM);
                    int idR = rs.getInt("id_requisito");
                    if (!rs.wasNull()) d.setIdRequisito(idR);
                    d.setNombreRequisito(rs.getString("nombre_requisito"));
                    d.setNombreOriginal(rs.getString("nombre_original"));
                    d.setNombreArchivo(rs.getString("nombre_archivo"));
                    d.setRutaArchivo(rs.getString("ruta_archivo"));
                    d.setTipoMime(rs.getString("tipo_mime"));
                    d.setTamanioBytes(rs.getLong("tamanio_bytes"));
                    d.setEstado(rs.getString("estado"));
                    d.setObservaciones(rs.getString("observaciones"));
                    Timestamp fs = rs.getTimestamp("fecha_subida");
                    if (fs != null) d.setFechaSubida(fs.toLocalDateTime());
                    lista.add(d);
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error listando documentos del estudiante {0}: {1}",
                    new Object[]{idEstudiante, e.getMessage()});
        }
        return lista;
    }

    public DocumentoEstudiante obtenerPorId(int idDocumento) {
        String sql = "SELECT id_documento, id_estudiante, id_matricula, id_requisito, nombre_requisito, " +
                     "nombre_original, nombre_archivo, ruta_archivo, tipo_mime, tamanio_bytes, estado, " +
                     "observaciones, fecha_subida " +
                     "FROM dbo.documento_estudiante WHERE id_documento = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDocumento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DocumentoEstudiante d = new DocumentoEstudiante();
                    d.setIdDocumento(rs.getInt("id_documento"));
                    d.setIdEstudiante(rs.getInt("id_estudiante"));
                    int idM = rs.getInt("id_matricula");
                    if (!rs.wasNull()) d.setIdMatricula(idM);
                    int idR = rs.getInt("id_requisito");
                    if (!rs.wasNull()) d.setIdRequisito(idR);
                    d.setNombreRequisito(rs.getString("nombre_requisito"));
                    d.setNombreOriginal(rs.getString("nombre_original"));
                    d.setNombreArchivo(rs.getString("nombre_archivo"));
                    d.setRutaArchivo(rs.getString("ruta_archivo"));
                    d.setTipoMime(rs.getString("tipo_mime"));
                    d.setTamanioBytes(rs.getLong("tamanio_bytes"));
                    d.setEstado(rs.getString("estado"));
                    d.setObservaciones(rs.getString("observaciones"));
                    Timestamp fs = rs.getTimestamp("fecha_subida");
                    if (fs != null) d.setFechaSubida(fs.toLocalDateTime());
                    return d;
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error obteniendo documento {0}: {1}",
                    new Object[]{idDocumento, e.getMessage()});
        }
        return null;
    }

    public boolean actualizarEstado(int idDocumento, String nuevoEstado, String observaciones, int idUsuarioReviso) throws SQLException {
        String sql = "UPDATE dbo.documento_estudiante SET estado = ?, observaciones = ?, " +
                     "fecha_revision = SYSDATETIME(), id_usuario_reviso = ? WHERE id_documento = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, observaciones);
            ps.setInt(3, idUsuarioReviso);
            ps.setInt(4, idDocumento);
            return ps.executeUpdate() > 0;
        }
    }
}
