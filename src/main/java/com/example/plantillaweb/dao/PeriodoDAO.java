package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.PeriodoAcademico;
import com.example.plantillaweb.model.TurnoPrograma;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de periodos y turnos académicos. */
public class PeriodoDAO {

    // --- PERIODOS ACADÉMICOS ---

    public List<PeriodoAcademico> listarPeriodos() throws SQLException {
        String sql = "SELECT id_periodo, codigo, nombre, ISNULL(anio_academico, YEAR(fecha_inicio)) AS anio_academico, fecha_inicio, fecha_fin, estado "
                +
                "FROM dbo.periodo_academico ORDER BY id_periodo DESC";
        List<PeriodoAcademico> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPeriodo(rs));
            }
        }
        return lista;
    }

    public List<Integer> listarAniosAcademicos() throws SQLException {
        String sql = "SELECT DISTINCT ISNULL(anio_academico, YEAR(fecha_inicio)) AS anio " +
                "FROM dbo.periodo_academico ORDER BY anio DESC";
        List<Integer> anios = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                anios.add(rs.getInt("anio"));
            }
        }
        if (anios.isEmpty()) {
            anios.add(2025);
            anios.add(2026);
        }
        return anios;
    }

    public List<PeriodoAcademico> listarPeriodosPorAnio(int anio) throws SQLException {
        String sql = "SELECT id_periodo, codigo, nombre, ISNULL(anio_academico, YEAR(fecha_inicio)) AS anio_academico, fecha_inicio, fecha_fin, estado "
                +
                "FROM dbo.periodo_academico " +
                "WHERE ISNULL(anio_academico, YEAR(fecha_inicio)) = ? " +
                "ORDER BY fecha_inicio ASC";
        List<PeriodoAcademico> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, anio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPeriodo(rs));
                }
            }
        }
        return lista;
    }

    public List<PeriodoAcademico> listarPeriodosPorPrograma(int idPrograma) throws SQLException {
        String sql = "SELECT DISTINCT p.id_periodo, p.codigo, p.nombre, ISNULL(p.anio_academico, YEAR(p.fecha_inicio)) AS anio_academico, p.fecha_inicio, p.fecha_fin, p.estado "
                +
                "FROM dbo.periodo_academico p " +
                "LEFT JOIN dbo.turno_programa tp ON p.id_periodo = tp.id_periodo " +
                "WHERE tp.id_programa = ? OR p.estado = 1 " +
                "ORDER BY p.id_periodo DESC";
        List<PeriodoAcademico> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPeriodo(rs));
                }
            }
        }
        return lista;
    }

    private PeriodoAcademico mapearPeriodo(ResultSet rs) throws SQLException {
        PeriodoAcademico p = new PeriodoAcademico();
        p.setIdPeriodo(rs.getInt("id_periodo"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setAnioAcademico(rs.getInt("anio_academico"));
        Date fi = rs.getDate("fecha_inicio");
        if (fi != null)
            p.setFechaInicio(fi.toLocalDate());
        Date ff = rs.getDate("fecha_fin");
        if (ff != null)
            p.setFechaFin(ff.toLocalDate());
        p.setEstado(rs.getBoolean("estado"));
        return p;
    }

    public PeriodoAcademico obtenerPeriodoPorId(int id) throws SQLException {
        String sql = "SELECT id_periodo, codigo, nombre, ISNULL(anio_academico, YEAR(fecha_inicio)) AS anio_academico, fecha_inicio, fecha_fin, estado FROM dbo.periodo_academico WHERE id_periodo=?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPeriodo(rs);
                }
            }
        }
        return null;
    }

    /** Periodo activo (para matrícula). Puede haber solo uno activo a la vez. */
    public PeriodoAcademico obtenerPeriodoActivo() throws SQLException {
        String sql = "SELECT TOP 1 id_periodo, codigo, nombre, fecha_inicio, fecha_fin, estado " +
                "FROM dbo.periodo_academico WHERE estado=1 ORDER BY id_periodo DESC";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                PeriodoAcademico p = new PeriodoAcademico();
                p.setIdPeriodo(rs.getInt("id_periodo"));
                p.setCodigo(rs.getString("codigo"));
                p.setNombre(rs.getString("nombre"));
                Date fi = rs.getDate("fecha_inicio");
                if (fi != null)
                    p.setFechaInicio(fi.toLocalDate());
                Date ff = rs.getDate("fecha_fin");
                if (ff != null)
                    p.setFechaFin(ff.toLocalDate());
                p.setEstado(true);
                return p;
            }
        }
        return null;
    }

    // --- TURNOS ---

    public List<TurnoPrograma> listarTurnosPorProgramaYPeriodo(int idPrograma, int idPeriodo) throws SQLException {
        String sql = "SELECT tp.id_turno_programa, tp.id_programa, tp.id_periodo, tp.turno, tp.dias, tp.horario, " +
                "       tp.vacantes_totales, tp.vacantes_ocupadas, tp.estado, " +
                "       prog.nombre AS nombre_programa, per.nombre AS nombre_periodo " +
                "FROM dbo.turno_programa tp " +
                "INNER JOIN dbo.programa prog ON prog.id_programa = tp.id_programa " +
                "INNER JOIN dbo.periodo_academico per ON per.id_periodo = tp.id_periodo " +
                "WHERE tp.id_programa = ? AND tp.id_periodo = ? AND tp.estado = 1 " +
                "ORDER BY tp.turno";
        List<TurnoPrograma> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            ps.setInt(2, idPeriodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(mapearTurno(rs));
            }
        }
        return lista;
    }

    public TurnoPrograma obtenerTurnoPorId(int idTurno) throws SQLException {
        String sql = "SELECT tp.id_turno_programa, tp.id_programa, tp.id_periodo, tp.turno, tp.dias, tp.horario, " +
                "       tp.vacantes_totales, tp.vacantes_ocupadas, tp.estado, " +
                "       prog.nombre AS nombre_programa, per.nombre AS nombre_periodo " +
                "FROM dbo.turno_programa tp " +
                "INNER JOIN dbo.programa prog ON prog.id_programa = tp.id_programa " +
                "INNER JOIN dbo.periodo_academico per ON per.id_periodo = tp.id_periodo " +
                "WHERE tp.id_turno_programa = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTurno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearTurno(rs) : null;
            }
        }
    }

    /**
     * Incrementa vacante ocupada (cuando se aprueba la matrícula). Evita superar el
     * total.
     */
    public boolean incrementarVacante(int idTurno) throws SQLException {
        String sql = "UPDATE dbo.turno_programa SET vacantes_ocupadas = vacantes_ocupadas + 1 " +
                "WHERE id_turno_programa = ? AND vacantes_ocupadas < vacantes_totales";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTurno);
            return ps.executeUpdate() > 0;
        }
    }

    private TurnoPrograma mapearTurno(ResultSet rs) throws SQLException {
        TurnoPrograma t = new TurnoPrograma();
        t.setIdTurnoPrograma(rs.getInt("id_turno_programa"));
        t.setIdPrograma(rs.getInt("id_programa"));
        t.setIdPeriodo(rs.getInt("id_periodo"));
        t.setTurno(rs.getString("turno"));
        t.setDias(rs.getString("dias"));
        t.setHorario(rs.getString("horario"));
        t.setVacantesTotales(rs.getInt("vacantes_totales"));
        t.setVacantesOcupadas(rs.getInt("vacantes_ocupadas"));
        t.setEstado(rs.getBoolean("estado"));
        t.setNombrePrograma(rs.getString("nombre_programa"));
        t.setNombrePeriodo(rs.getString("nombre_periodo"));
        return t;
    }

    /**
     * Verifica si ya existe un periodo con el código indicado (excluyendo un ID en edición).
     */
    public boolean existeCodigo(String codigo, int excluirId) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.periodo_academico WHERE UPPER(LTRIM(RTRIM(codigo))) = UPPER(LTRIM(RTRIM(?))) AND id_periodo <> ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Inserta un nuevo período académico y asigna el ID generado.
     */
    public int insertarPeriodo(PeriodoAcademico p) throws SQLException {
        String sql = "INSERT INTO dbo.periodo_academico (codigo, nombre, anio_academico, fecha_inicio, fecha_fin, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getAnioAcademico());
            ps.setDate(4, Date.valueOf(p.getFechaInicio()));
            ps.setDate(5, Date.valueOf(p.getFechaFin()));
            ps.setBoolean(6, p.isEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setIdPeriodo(id);
                    return id;
                }
            }
        }
        return 0;
    }

    /**
     * Actualiza un período académico existente.
     */
    public boolean actualizarPeriodo(PeriodoAcademico p) throws SQLException {
        String sql = "UPDATE dbo.periodo_academico " +
                     "SET codigo = ?, nombre = ?, anio_academico = ?, fecha_inicio = ?, fecha_fin = ?, estado = ? " +
                     "WHERE id_periodo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getAnioAcademico());
            ps.setDate(4, Date.valueOf(p.getFechaInicio()));
            ps.setDate(5, Date.valueOf(p.getFechaFin()));
            ps.setBoolean(6, p.isEstado());
            ps.setInt(7, p.getIdPeriodo());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Activa o cierra un período académico.
     */
    public boolean cambiarEstadoPeriodo(int idPeriodo, boolean activo) throws SQLException {
        String sql = "UPDATE dbo.periodo_academico SET estado = ? WHERE id_periodo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idPeriodo);
            return ps.executeUpdate() == 1;
        }
    }
}
