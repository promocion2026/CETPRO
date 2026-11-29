package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Todo el SQL de la tabla producto vive aquí. Mismo patrón que PersonaDAO: PreparedStatement
 * con "?", try-with-resources, y baja lógica (estado = 0) en vez de borrar filas.
 */
public class ProductoDAO {

    /** Lista paginada de productos activos, filtrando por nombre. */
    public List<Producto> listar(String buscar, int pagina, int porPagina) throws SQLException {
        String sql = "SELECT id, nombre, precio, cantidad, estado, fecha_creacion, fecha_actualizacion " +
                "FROM dbo.producto " +
                "WHERE estado = 1 AND nombre LIKE ? " +
                "ORDER BY id " +
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String patron = "%" + (buscar == null ? "" : buscar.trim()) + "%";
        int desde = Math.max(pagina - 1, 0) * porPagina;

        List<Producto> productos = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setInt(2, desde);
            ps.setInt(3, porPagina);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapear(rs));
                }
            }
        }
        return productos;
    }

    /** Cuenta cuántos productos activos cumplen el mismo filtro que listar(), para la paginación.
     *  Importante: el WHERE debe ser IDENTICO al de listar(), si no la paginación queda mal. */
    public int contar(String buscar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.producto WHERE estado = 1 AND nombre LIKE ?";
        String patron = "%" + (buscar == null ? "" : buscar.trim()) + "%";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patron);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Producto obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, precio, cantidad, estado, fecha_creacion, fecha_actualizacion " +
                "FROM dbo.producto WHERE id = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Inserta un producto nuevo, deja el id generado en el propio objeto y marca fecha_creacion. */
    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO dbo.producto (nombre, precio, cantidad, estado, fecha_creacion) " +
                "VALUES (?, ?, ?, 1, SYSDATETIME())";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getPrecio());
            ps.setString(3, p.getCantidad());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    /** Actualiza los datos del producto y refresca fecha_actualizacion. */
    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE dbo.producto SET nombre = ?, precio = ?, cantidad = ?, fecha_actualizacion = SYSDATETIME() " +
                "WHERE id = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getPrecio());
            ps.setString(3, p.getCantidad());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    /** Baja lógica: nunca se borra la fila, solo se marca estado = 0. */
    public void eliminar(int id) throws SQLException {
        String sql = "UPDATE dbo.producto SET estado = 0 WHERE id = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setPrecio(rs.getString("precio"));
        p.setCantidad(rs.getString("cantidad"));
        p.setEstado(rs.getBoolean("estado"));
        Timestamp creacion = rs.getTimestamp("fecha_creacion");
        if (creacion != null) {
            p.setFecha_creacion(creacion.toLocalDateTime());
        }
        Timestamp actualizacion = rs.getTimestamp("fecha_actualizacion");
        if (actualizacion != null) {
            p.setFecha_actualizacion(actualizacion.toLocalDateTime());
        }
        return p;
    }
}
