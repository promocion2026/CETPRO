package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Todo el SQL de la tabla usuario vive aquí. Los servlets solo llaman a estos métodos.
 * Regla de la casa: siempre PreparedStatement con "?", nunca concatenar valores en el SQL,
 * y siempre try-with-resources para que Connection/PreparedStatement/ResultSet se cierren solos.
 */
public class UsuarioDAO {

    private static final String SELECT_BASE =
            "SELECT u.id_usuario, u.nombres, u.apellidos, u.dni, u.email, u.usuario, u.password, " +
            "       u.id_rol, r.nombre AS nombre_rol, u.estado, u.foto, u.fecha_registro " +
            "FROM dbo.usuario u INNER JOIN dbo.rol r ON r.id_rol = u.id_rol ";

    /** Lista paginada de usuarios (activos e inactivos), filtrando por nombres/apellidos/DNI/usuario. */
    public List<Usuario> listar(String buscar, int pagina, int porPagina) throws SQLException {
        String sql = SELECT_BASE +
                "WHERE (u.nombres LIKE ? OR u.apellidos LIKE ? OR u.dni LIKE ? OR u.usuario LIKE ?) " +
                "ORDER BY u.id_usuario " +
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String patron = "%" + (buscar == null ? "" : buscar.trim()) + "%";
        int desde = Math.max(pagina - 1, 0) * porPagina;

        List<Usuario> usuarios = new ArrayList<>();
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
                    usuarios.add(mapear(rs));
                }
            }
        }
        return usuarios;
    }

    /** Cuenta cuántos usuarios cumplen el mismo filtro que listar(), para la paginación. */
    public int contar(String buscar) throws SQLException {
        String sql = "SELECT COUNT(*) " +
                "FROM dbo.usuario u " +
                "WHERE (u.nombres LIKE ? OR u.apellidos LIKE ? OR u.dni LIKE ? OR u.usuario LIKE ?)";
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

    /** Busca un usuario por id, sin importar si está activo (lo necesita, por ejemplo, editar). */
    public Usuario obtenerPorId(int idUsuario) throws SQLException {
        String sql = SELECT_BASE + "WHERE u.id_usuario = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Busca por nombre de usuario, solo entre los activos. Lo usa el login. */
    public Usuario buscarPorUsuario(String usuario) throws SQLException {
        String sql = SELECT_BASE + "WHERE u.estado = 1 AND u.usuario = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Inserta un usuario nuevo y deja el id generado en el propio objeto. */
    public void insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO dbo.usuario (nombres, apellidos, dni, email, usuario, password, id_rol, estado, foto) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 1, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombres());
            ps.setString(2, u.getApellidos());
            ps.setString(3, u.getDni());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getUsuario());
            ps.setString(6, u.getPassword());
            ps.setInt(7, u.getIdRol());
            ps.setString(8, u.getFoto());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setIdUsuario(rs.getInt(1));
                }
            }
        }
    }

    /** Actualiza los datos del usuario. Si password viene vacía, NO se toca la contraseña actual. */
    /** Si password o foto vienen null, es que no se tocan: se conserva lo que ya había. */
    public void actualizar(Usuario u) throws SQLException {
        boolean cambiaPassword = u.getPassword() != null && !u.getPassword().isBlank();
        boolean cambiaFoto = u.getFoto() != null;
        String sql = "UPDATE dbo.usuario SET nombres = ?, apellidos = ?, dni = ?, email = ?, usuario = ?, id_rol = ?, estado = ?" +
                (cambiaPassword ? ", password = ?" : "") +
                (cambiaFoto ? ", foto = ?" : "") +
                " WHERE id_usuario = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, u.getNombres());
            ps.setString(i++, u.getApellidos());
            ps.setString(i++, u.getDni());
            ps.setString(i++, u.getEmail());
            ps.setString(i++, u.getUsuario());
            ps.setInt(i++, u.getIdRol());
            ps.setBoolean(i++, u.isEstado());
            if (cambiaPassword) {
                ps.setString(i++, u.getPassword());
            }
            if (cambiaFoto) {
                ps.setString(i++, u.getFoto());
            }
            ps.setInt(i, u.getIdUsuario());
            ps.executeUpdate();
        }
    }

    /** Cambia solo la contraseña (ya encriptada) de un usuario. Lo usa "Mi perfil". */
    public void cambiarPassword(int idUsuario, String nuevoHash) throws SQLException {
        String sql = "UPDATE dbo.usuario SET password = ? WHERE id_usuario = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoHash);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Baja lógica: nunca se borra la fila, solo se marca estado = 0. */
    public void eliminar(int idUsuario) throws SQLException {
        String sql = "UPDATE dbo.usuario SET estado = 0 WHERE id_usuario = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Baja física: borra la fila de verdad. Solo se usa sobre usuarios que ya estaban inactivos. */
    public void eliminarDefinitivo(int idUsuario) throws SQLException {
        String sql = "DELETE FROM dbo.usuario WHERE id_usuario = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    /** true si el DNI ya está usado por OTRO usuario (idExcluir = el propio id al editar, 0 al crear). */
    public boolean existeDni(String dni, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.usuario WHERE dni = ? AND id_usuario <> ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** true si el nombre de usuario ya está usado por OTRO usuario. */
    public boolean existeUsuario(String usuario, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.usuario WHERE usuario = ? AND id_usuario <> ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Cuenta usuarios activos, para la tarjeta del dashboard. */
    public int contarActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.usuario WHERE estado = 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombres(rs.getString("nombres"));
        u.setApellidos(rs.getString("apellidos"));
        u.setDni(rs.getString("dni"));
        u.setEmail(rs.getString("email"));
        u.setUsuario(rs.getString("usuario"));
        u.setPassword(rs.getString("password"));
        u.setIdRol(rs.getInt("id_rol"));
        u.setNombreRol(rs.getString("nombre_rol"));
        u.setEstado(rs.getBoolean("estado"));
        u.setFoto(rs.getString("foto"));
        Timestamp fecha = rs.getTimestamp("fecha_registro");
        if (fecha != null) {
            u.setFechaRegistro(fecha.toLocalDateTime());
        }
        return u;
    }
}
