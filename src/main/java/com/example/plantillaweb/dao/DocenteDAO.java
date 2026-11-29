package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Docente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Todo el SQL de la tabla docente vive aquí. Mismo patrón que PersonaDAO. */
public class DocenteDAO {

    /** Lista todos los docentes activos ordenados por apellido (para selects y asignaciones). */
    public List<Docente> listarTodos() throws SQLException {
        String sql = "SELECT id_docente, nombre, apellido, dni, especialidad, telefono, estado, fecha_registro " +
                "FROM dbo.docente WHERE estado = 1 ORDER BY apellido, nombre";
        List<Docente> docentes = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                docentes.add(mapear(rs));
            }
        }
        return docentes;
    }

    /** Lista paginada de docentes (activos e inactivos), filtrando por nombre/apellido/DNI/especialidad. */
    public List<Docente> listar(String buscar, int pagina, int porPagina) throws SQLException {
        String sql = "SELECT id_docente, nombre, apellido, dni, especialidad, telefono, estado, fecha_registro " +
                "FROM dbo.docente " +
                "WHERE (nombre LIKE ? OR apellido LIKE ? OR dni LIKE ? OR especialidad LIKE ?) " +
                "ORDER BY estado DESC, apellido, nombre " +
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String patron = "%" + (buscar == null ? "" : buscar.trim()) + "%";
        int desde = Math.max(pagina - 1, 0) * porPagina;

        List<Docente> docentes = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ps.setString(4, patron);
            ps.setInt(5, desde);
            ps.setInt(6, porPagina);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    docentes.add(mapear(rs));
                }
            }
        }
        return docentes;
    }

    /** Cuenta cuántos docentes activos cumplen el filtro (usado por Dashboard y paginación). */
    public int contar(String buscar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.docente " +
                "WHERE estado = 1 AND (nombre LIKE ? OR apellido LIKE ? OR dni LIKE ? OR especialidad LIKE ?)";
        String patron = "%" + (buscar == null ? "" : buscar.trim()) + "%";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ps.setString(4, patron);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Docente obtenerPorId(int idDocente) throws SQLException {
        String sql = "SELECT id_docente, nombre, apellido, dni, especialidad, telefono, estado, fecha_registro " +
                "FROM dbo.docente WHERE id_docente = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDocente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Inserta un docente nuevo y deja el id generado en el propio objeto. */
    public void insertar(Docente d) throws SQLException {
        String sql = "INSERT INTO dbo.docente (nombre, apellido, dni, especialidad, telefono, estado) " +
                "VALUES (?, ?, ?, ?, ?, 1)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getNombre());
            ps.setString(2, d.getApellido());
            ps.setString(3, d.getDni());
            ps.setString(4, d.getEspecialidad());
            ps.setString(5, d.getTelefono());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setIdDocente(rs.getInt(1));
                }
            }
        }
    }

    public void actualizar(Docente d) throws SQLException {
        String sql = "UPDATE dbo.docente SET nombre = ?, apellido = ?, dni = ?, especialidad = ?, telefono = ? " +
                "WHERE id_docente = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getNombre());
            ps.setString(2, d.getApellido());
            ps.setString(3, d.getDni());
            ps.setString(4, d.getEspecialidad());
            ps.setString(5, d.getTelefono());
            ps.setInt(6, d.getIdDocente());
            ps.executeUpdate();
        }
    }

    /** Baja lógica: nunca se borra la fila, solo se marca estado = 0. */
    public void eliminar(int idDocente) throws SQLException {
        cambiarEstado(idDocente, false);
    }

    /** Activa o desactiva un docente lógicamente. */
    public void cambiarEstado(int idDocente, boolean activo) throws SQLException {
        String sql = "UPDATE dbo.docente SET estado = ? WHERE id_docente = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idDocente);
            ps.executeUpdate();
        }
    }

    /** true si el DNI ya está usado por OTRO docente (idExcluir = el propio id al editar, 0 al crear). */
    public boolean existeDni(String dni, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.docente WHERE dni = ? AND id_docente <> ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Docente mapear(ResultSet rs) throws SQLException {
        Docente d = new Docente();
        d.setIdDocente(rs.getInt("id_docente"));
        d.setNombre(rs.getString("nombre"));
        d.setApellido(rs.getString("apellido"));
        d.setDni(rs.getString("dni"));
        d.setEspecialidad(rs.getString("especialidad"));
        d.setTelefono(rs.getString("telefono"));
        d.setEstado(rs.getBoolean("estado"));
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            d.setFechaRegistro(fecha.toLocalDateTime());
        }
        return d;
    }
}
