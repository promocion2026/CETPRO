package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Programa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla dbo.programa.
 */
public class ProgramaDAO {

    private static Programa mapear(ResultSet rs) throws SQLException {
        Programa p = new Programa();
        p.setIdPrograma(rs.getInt("id_programa"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setDuracionHoras(rs.getInt("duracion_horas"));
        p.setDuracionTexto(rs.getString("duracion_texto"));
        p.setRequisitos(rs.getString("requisitos"));
        p.setCostoMatricula(rs.getBigDecimal("costo_matricula"));
        p.setImagen(rs.getString("imagen"));
        p.setEstado(rs.getString("estado"));
        Timestamp ts = rs.getTimestamp("fecha_registro");
        if (ts != null)
            p.setFechaRegistro(ts.toLocalDateTime());
        // Campos opcionales de conteos
        try {
            p.setTotalVacantes(rs.getInt("total_vacantes"));
        } catch (SQLException ignored) {
        }
        try {
            p.setVacantesOcupadas(rs.getInt("vacantes_ocupadas"));
        } catch (SQLException ignored) {
        }
        try {
            p.setTotalCursos(rs.getInt("total_cursos"));
        } catch (SQLException ignored) {
        }
        try {
            p.setTotalTurnos(rs.getInt("total_turnos"));
        } catch (SQLException ignored) {
        }
        try {
            p.setTotalMatriculas(rs.getInt("total_matriculas"));
        } catch (SQLException ignored) {
        }
        return p;
    }

    private static final String SELECT_CON_CONTEOS = "SELECT p.*, " +
            "(SELECT COUNT(1) FROM dbo.curso c WHERE c.id_programa = p.id_programa AND c.estado = 1) AS total_cursos, "
            +
            "(SELECT COUNT(1) FROM dbo.turno_programa tp WHERE tp.id_programa = p.id_programa AND tp.estado = 1) AS total_turnos, "
            +
            "(SELECT COUNT(1) FROM dbo.matricula m WHERE m.id_programa = p.id_programa) AS total_matriculas " +
            "FROM dbo.programa p ";

    /**
     * Todos los programas activos para consulta general ('disponible' /
     * 'sin_vacantes').
     */
    public List<Programa> listarActivos() throws SQLException {
        String sql = SELECT_CON_CONTEOS + "WHERE p.estado IN ('disponible','sin_vacantes') ORDER BY p.nombre";
        List<Programa> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                lista.add(mapear(rs));
        }
        return lista;
    }

    /**
     * Programas con oferta académica activa listos para matrícula:
     * estado 'disponible' o 'sin_vacantes', y al menos un curso activo y un turno
     * activo.
     */
    public List<Programa> listarConOfertaActiva() throws SQLException {
        String sql = SELECT_CON_CONTEOS +
                "WHERE p.estado IN ('disponible','sin_vacantes') " +
                "AND EXISTS (SELECT 1 FROM dbo.curso c WHERE c.id_programa = p.id_programa AND c.estado = 1) " +
                "AND EXISTS (SELECT 1 FROM dbo.turno_programa tp WHERE tp.id_programa = p.id_programa AND tp.estado = 1) "
                +
                "ORDER BY p.nombre";
        List<Programa> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                lista.add(mapear(rs));
        }
        return lista;
    }

    /**
     * Programas editables en gestión académica/cursos (disponibles, sin vacantes y
     * en configuración;
     * excluye históricos e inactivos).
     */
    public List<Programa> listarConfigurables() throws SQLException {
        String sql = SELECT_CON_CONTEOS +
                "WHERE p.estado IN ('disponible','sin_vacantes','en_configuracion') " +
                "ORDER BY p.nombre";
        List<Programa> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                lista.add(mapear(rs));
        }
        return lista;
    }

    /** Todos los programas con sus conteos (para administración e historial). */
    public List<Programa> listarTodos() throws SQLException {
        String sql = SELECT_CON_CONTEOS + "ORDER BY p.nombre";
        List<Programa> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                lista.add(mapear(rs));
        }
        return lista;
    }

    /** Obtiene un programa por su ID con conteos de cursos, turnos y matrículas. */
    public Programa obtenerPorId(int id) throws SQLException {
        String sql = SELECT_CON_CONTEOS + "WHERE p.id_programa = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Verifica si existe otro programa con el mismo código. */
    public boolean existeCodigo(String codigo, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.programa " +
                "WHERE UPPER(LTRIM(RTRIM(codigo))) = UPPER(LTRIM(RTRIM(?))) " +
                (idExcluir > 0 ? "AND id_programa <> ?" : "");
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (idExcluir > 0)
                ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Verifica si existe otro programa con el mismo nombre. */
    public boolean existeNombre(String nombre, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.programa " +
                "WHERE LOWER(LTRIM(RTRIM(nombre))) = LOWER(LTRIM(RTRIM(?))) " +
                (idExcluir > 0 ? "AND id_programa <> ?" : "");
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            if (idExcluir > 0)
                ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Inserta un programa nuevo. Devuelve el ID generado. */
    public int insertar(Programa p) throws SQLException {
        String sql = "INSERT INTO dbo.programa (codigo,nombre,descripcion,duracion_horas,duracion_texto,requisitos,costo_matricula,imagen,estado) "
                +
                "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setInt(4, p.getDuracionHoras());
            ps.setString(5, p.getDuracionTexto());
            ps.setString(6, p.getRequisitos());
            ps.setBigDecimal(7, p.getCostoMatricula());
            ps.setString(8, p.getImagen());
            ps.setString(9, p.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Actualiza los datos de un programa. */
    public void actualizar(Programa p) throws SQLException {
        String sql = "UPDATE dbo.programa SET codigo=?,nombre=?,descripcion=?,duracion_horas=?,duracion_texto=?,requisitos=?,costo_matricula=?,imagen=?,estado=? "
                +
                "WHERE id_programa=?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setInt(4, p.getDuracionHoras());
            ps.setString(5, p.getDuracionTexto());
            ps.setString(6, p.getRequisitos());
            ps.setBigDecimal(7, p.getCostoMatricula());
            ps.setString(8, p.getImagen());
            ps.setString(9, p.getEstado());
            ps.setInt(10, p.getIdPrograma());
            ps.executeUpdate();
        }
    }

    /**
     * Cambia solo el estado
     * (disponible/sin_vacantes/en_configuracion/historico/inactivo).
     */
    public void cambiarEstado(int idPrograma, String nuevoEstado) throws SQLException {
        String sql = "UPDATE dbo.programa SET estado=? WHERE id_programa=?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idPrograma);
            ps.executeUpdate();
        }
    }
}
