package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.RequisitoAcademico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequisitoDAO {

    public List<RequisitoAcademico> listarTodos() {
        List<RequisitoAcademico> lista = new ArrayList<>();
        String sql = "SELECT id_requisito, codigo, nombre, descripcion, ciclo, obligatorio, estado " +
                     "FROM dbo.requisito_academico WHERE estado = 1 ORDER BY id_requisito ASC";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RequisitoAcademico r = new RequisitoAcademico();
                r.setIdRequisito(rs.getInt("id_requisito"));
                r.setCodigo(rs.getString("codigo"));
                r.setNombre(rs.getString("nombre"));
                r.setDescripcion(rs.getString("descripcion"));
                r.setCiclo(rs.getString("ciclo"));
                r.setObligatorio(rs.getBoolean("obligatorio"));
                r.setEstado(rs.getBoolean("estado"));
                lista.add(r);
            }
        } catch (SQLException e) {
            // Fallback si la tabla aún no se ha ejecutado
            lista = obtenerRequisitosPorDefecto();
        }
        if (lista.isEmpty()) {
            lista = obtenerRequisitosPorDefecto();
        }
        return lista;
    }

    public List<RequisitoAcademico> listarPorCiclo(String ciclo) {
        List<RequisitoAcademico> todos = listarTodos();
        if (ciclo == null || ciclo.isBlank()) return todos;
        List<RequisitoAcademico> filtrados = new ArrayList<>();
        for (RequisitoAcademico r : todos) {
            if ("Ambos".equalsIgnoreCase(r.getCiclo()) || r.getCiclo().equalsIgnoreCase(ciclo)) {
                filtrados.add(r);
            }
        }
        return filtrados;
    }

    public List<RequisitoAcademico> obtenerRequisitosPorDefecto() {
        List<RequisitoAcademico> lista = new ArrayList<>();
        lista.add(new RequisitoAcademico(1, "REQ-DNI", "Copia de DNI o documento de identidad", "Documento vigente por ambas caras", "Ambos", true));
        lista.add(new RequisitoAcademico(2, "REQ-FICHA", "Ficha de matrícula firmada", "Ficha debidamente firmada", "Ambos", true));
        lista.add(new RequisitoAcademico(3, "REQ-FOTO", "Fotografía para registro académico", "Foto formal tamaño carné", "Ambos", true));
        lista.add(new RequisitoAcademico(4, "REQ-PRIM", "Certificado de estudios primarios", "Requerido para ciclo técnico", "Técnico", false));
        lista.add(new RequisitoAcademico(5, "REQ-APOD", "Documentación del apoderado", "Para menores de edad", "Ambos", false));
        lista.add(new RequisitoAcademico(6, "REQ-ADIC", "Documento complementario", "Opcional", "Ambos", false));
        return lista;
    }
}
