package com.example.plantillaweb.dao;

import com.example.plantillaweb.model.Persona;
import com.example.plantillaweb.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    public int guardar(Persona persona) throws SQLException {
        String sql = "INSERT INTO dbo.persona (nombre, apellido, dni, telefono, estado) OUTPUT INSERTED.id_persona VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setString(3, persona.getDni());
            ps.setString(4, persona.getTelefono());
            ps.setBoolean(5, persona.isEstado());
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    public void insertar(Persona persona) throws SQLException {
        String sql = "INSERT INTO dbo.persona (nombre, apellido, dni, telefono, estado, fecha_registro) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setString(3, persona.getDni());
            ps.setString(4, persona.getTelefono());
            ps.setBoolean(5, persona.isEstado());
            ps.setObject(6, persona.getFechaRegistro());
            ps.executeUpdate();
        }
    }

    public void actualizar(Persona persona) throws SQLException {
        String sql = "UPDATE dbo.persona SET nombre=?, apellido=?, dni=?, telefono=?, estado=? WHERE id_persona=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setString(3, persona.getDni());
            ps.setString(4, persona.getTelefono());
            ps.setBoolean(5, persona.isEstado());
            ps.setInt(6, persona.getIdPersona());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.persona WHERE id_persona=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int contar(String filtro) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.persona WHERE nombre LIKE ? OR dni LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String busqueda = "%" + filtro + "%";
            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    public List<Persona> listar(String filtro, int pagina, int registrosPorPagina) throws SQLException {
        List<Persona> lista = new ArrayList<>();
        int offset = (pagina - 1) * registrosPorPagina;
        String sql = "SELECT * FROM dbo.persona WHERE nombre LIKE ? OR dni LIKE ? ORDER BY id_persona OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String busqueda = "%" + filtro + "%";
            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            ps.setInt(3, offset);
            ps.setInt(4, registrosPorPagina);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Persona p = new Persona();
                p.setIdPersona(rs.getInt("id_persona"));
                p.setNombre(rs.getString("nombre"));
                p.setApellido(rs.getString("apellido"));
                p.setDni(rs.getString("dni"));
                p.setTelefono(rs.getString("telefono"));
                p.setEstado(rs.getBoolean("estado"));
                lista.add(p);
            }
        }
        return lista;
    }

    public boolean existeDni(String dni, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.persona WHERE dni=? AND id_persona<>?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, idExcluir);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }
}