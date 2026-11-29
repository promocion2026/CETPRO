package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Curso;
import com.example.plantillaweb.model.MatriculaCurso;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestión de cursos y módulos formativos del CETPRO.
 */
public class CursoDAO {

    public List<Curso> listarTodos() throws SQLException {
        String sql = "SELECT c.id_curso, c.codigo, c.nombre, c.creditos, c.horas_semanales, c.semestre, " +
                     "ISNULL(c.ciclo, 'Ambos') AS ciclo, " +
                     "c.id_programa, c.id_modulo_formativo, c.id_docente, c.id_periodo, c.estado, " +
                     "p.nombre AS nombre_programa, " +
                     "mf.nombre AS nombre_modulo, mf.codigo AS codigo_modulo, " +
                     "(d.nombre + ' ' + d.apellido) AS nombre_docente, d.dni AS dni_docente, " +
                     "per.codigo AS codigo_periodo, " +
                     "(SELECT COUNT(1) FROM dbo.matricula_curso mc WHERE mc.id_curso = c.id_curso) AS total_estudiantes " +
                     "FROM dbo.curso c " +
                     "INNER JOIN dbo.programa p ON c.id_programa = p.id_programa " +
                     "LEFT JOIN dbo.modulo_formativo mf ON c.id_modulo_formativo = mf.id_modulo_formativo " +
                     "LEFT JOIN dbo.docente d ON c.id_docente = d.id_docente " +
                     "LEFT JOIN dbo.periodo_academico per ON c.id_periodo = per.id_periodo " +
                     "ORDER BY p.nombre, ISNULL(c.ciclo,'Ambos'), c.semestre, c.codigo";

        List<Curso> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Curso> listarPorPrograma(int idPrograma) throws SQLException {
        String sql = "SELECT c.id_curso, c.codigo, c.nombre, c.creditos, c.horas_semanales, c.semestre, " +
                     "ISNULL(c.ciclo, 'Ambos') AS ciclo, " +
                     "c.id_programa, c.id_modulo_formativo, c.id_docente, c.id_periodo, c.estado, " +
                     "p.nombre AS nombre_programa, " +
                     "mf.nombre AS nombre_modulo, mf.codigo AS codigo_modulo, " +
                     "(d.nombre + ' ' + d.apellido) AS nombre_docente, d.dni AS dni_docente, " +
                     "per.codigo AS codigo_periodo, " +
                     "(SELECT COUNT(1) FROM dbo.matricula_curso mc WHERE mc.id_curso = c.id_curso) AS total_estudiantes " +
                     "FROM dbo.curso c " +
                     "INNER JOIN dbo.programa p ON c.id_programa = p.id_programa " +
                     "LEFT JOIN dbo.modulo_formativo mf ON c.id_modulo_formativo = mf.id_modulo_formativo " +
                     "LEFT JOIN dbo.docente d ON c.id_docente = d.id_docente " +
                     "LEFT JOIN dbo.periodo_academico per ON c.id_periodo = per.id_periodo " +
                     "WHERE c.id_programa = ? AND c.estado = 1 " +
                     "ORDER BY ISNULL(c.ciclo,'Ambos'), c.semestre, c.codigo";

        List<Curso> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Curso> listarPorProgramaYPeriodo(int idPrograma, Integer idPeriodo) throws SQLException {
        if (idPeriodo == null || idPeriodo <= 0) {
            return listarPorPrograma(idPrograma);
        }
        String sql = "SELECT c.id_curso, c.codigo, c.nombre, c.creditos, c.horas_semanales, c.semestre, " +
                     "ISNULL(c.ciclo, 'Ambos') AS ciclo, " +
                     "c.id_programa, c.id_modulo_formativo, c.id_docente, c.id_periodo, c.estado, " +
                     "p.nombre AS nombre_programa, " +
                     "mf.nombre AS nombre_modulo, mf.codigo AS codigo_modulo, " +
                     "(d.nombre + ' ' + d.apellido) AS nombre_docente, d.dni AS dni_docente, " +
                     "per.codigo AS codigo_periodo, " +
                     "(SELECT COUNT(1) FROM dbo.matricula_curso mc WHERE mc.id_curso = c.id_curso) AS total_estudiantes " +
                     "FROM dbo.curso c " +
                     "INNER JOIN dbo.programa p ON c.id_programa = p.id_programa " +
                     "LEFT JOIN dbo.modulo_formativo mf ON c.id_modulo_formativo = mf.id_modulo_formativo " +
                     "LEFT JOIN dbo.docente d ON c.id_docente = d.id_docente " +
                     "LEFT JOIN dbo.periodo_academico per ON c.id_periodo = per.id_periodo " +
                     "WHERE c.id_programa = ? AND (c.id_periodo = ? OR c.id_periodo IS NULL) AND c.estado = 1 " +
                     "ORDER BY ISNULL(c.ciclo,'Ambos'), c.semestre, c.codigo";

        List<Curso> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            ps.setInt(2, idPeriodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Curso obtenerPorId(int idCurso) throws SQLException {
        String sql = "SELECT c.id_curso, c.codigo, c.nombre, c.creditos, c.horas_semanales, c.semestre, " +
                     "ISNULL(c.ciclo, 'Ambos') AS ciclo, " +
                     "c.id_programa, c.id_modulo_formativo, c.id_docente, c.id_periodo, c.estado, " +
                     "p.nombre AS nombre_programa, " +
                     "mf.nombre AS nombre_modulo, mf.codigo AS codigo_modulo, " +
                     "(d.nombre + ' ' + d.apellido) AS nombre_docente, d.dni AS dni_docente, " +
                     "per.codigo AS codigo_periodo, " +
                     "(SELECT COUNT(1) FROM dbo.matricula_curso mc WHERE mc.id_curso = c.id_curso) AS total_estudiantes " +
                     "FROM dbo.curso c " +
                     "INNER JOIN dbo.programa p ON c.id_programa = p.id_programa " +
                     "LEFT JOIN dbo.modulo_formativo mf ON c.id_modulo_formativo = mf.id_modulo_formativo " +
                     "LEFT JOIN dbo.docente d ON c.id_docente = d.id_docente " +
                     "LEFT JOIN dbo.periodo_academico per ON c.id_periodo = per.id_periodo " +
                     "WHERE c.id_curso = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCurso);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    public boolean asignarDocente(int idCurso, Integer idDocente) throws SQLException {
        String sql = "UPDATE dbo.curso SET id_docente = ? WHERE id_curso = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (idDocente != null && idDocente > 0) {
                ps.setInt(1, idDocente);
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setInt(2, idCurso);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean guardar(Curso c) throws SQLException {
        String sql = "INSERT INTO dbo.curso (codigo, nombre, creditos, horas_semanales, semestre, ciclo, id_programa, id_modulo_formativo, id_docente, id_periodo, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setInt(3, c.getCreditos());
            ps.setInt(4, c.getHorasSemanales());
            ps.setString(5, c.getSemestre());
            ps.setString(6, c.getCiclo() != null ? c.getCiclo() : "Ambos");
            ps.setInt(7, c.getIdPrograma());
            if (c.getIdModuloFormativo() != null && c.getIdModuloFormativo() > 0) ps.setInt(8, c.getIdModuloFormativo());
            else ps.setNull(8, Types.INTEGER);
            if (c.getIdDocente() != null && c.getIdDocente() > 0) ps.setInt(9, c.getIdDocente());
            else ps.setNull(9, Types.INTEGER);
            if (c.getIdPeriodo() != null && c.getIdPeriodo() > 0) ps.setInt(10, c.getIdPeriodo());
            else ps.setNull(10, Types.INTEGER);
            ps.setBoolean(11, c.isEstado());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) c.setIdCurso(gk.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public boolean actualizar(Curso c) throws SQLException {
        String sql = "UPDATE dbo.curso SET codigo = ?, nombre = ?, creditos = ?, horas_semanales = ?, semestre = ?, ciclo = ?, " +
                     "id_programa = ?, id_modulo_formativo = ?, id_docente = ?, id_periodo = ?, estado = ? WHERE id_curso = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setInt(3, c.getCreditos());
            ps.setInt(4, c.getHorasSemanales());
            ps.setString(5, c.getSemestre());
            ps.setString(6, c.getCiclo() != null ? c.getCiclo() : "Ambos");
            ps.setInt(7, c.getIdPrograma());
            if (c.getIdModuloFormativo() != null && c.getIdModuloFormativo() > 0) ps.setInt(8, c.getIdModuloFormativo());
            else ps.setNull(8, Types.INTEGER);
            if (c.getIdDocente() != null && c.getIdDocente() > 0) ps.setInt(9, c.getIdDocente());
            else ps.setNull(9, Types.INTEGER);
            if (c.getIdPeriodo() != null && c.getIdPeriodo() > 0) ps.setInt(10, c.getIdPeriodo());
            else ps.setNull(10, Types.INTEGER);
            ps.setBoolean(11, c.isEstado());
            ps.setInt(12, c.getIdCurso());
            return ps.executeUpdate() > 0;
        }
    }

    public int contarCursos() throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.curso WHERE estado = 1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<MatriculaCurso> listarPorMatricula(int idMatricula) throws SQLException {
        String sql = "SELECT mc.id_matricula_curso, mc.id_matricula, mc.id_curso, mc.id_docente, mc.tipo_cursado, mc.estado, mc.nota_final, " +
                     "c.codigo AS codigo_curso, c.nombre AS nombre_curso, c.creditos, c.horas_semanales, c.semestre, " +
                     "ISNULL(d.nombre + ' ' + d.apellido, ISNULL(cd.nombre + ' ' + cd.apellido, 'Docente por asignar')) AS nombre_docente, " +
                     "ISNULL(d.dni, ISNULL(cd.dni, '')) AS dni_docente, " +
                     "ISNULL(d.especialidad, ISNULL(cd.especialidad, '')) AS especialidad_docente " +
                     "FROM dbo.matricula_curso mc " +
                     "INNER JOIN dbo.curso c ON mc.id_curso = c.id_curso " +
                     "LEFT JOIN dbo.docente d ON mc.id_docente = d.id_docente " +
                     "LEFT JOIN dbo.docente cd ON c.id_docente = cd.id_docente " +
                     "WHERE mc.id_matricula = ? " +
                     "ORDER BY c.semestre, c.codigo";
        List<MatriculaCurso> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMatricula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MatriculaCurso mc = new MatriculaCurso();
                    mc.setIdMatriculaCurso(rs.getInt("id_matricula_curso"));
                    mc.setIdMatricula(rs.getInt("id_matricula"));
                    mc.setIdCurso(rs.getInt("id_curso"));
                    int doc = rs.getInt("id_docente");
                    mc.setIdDocente(rs.wasNull() ? null : doc);
                    mc.setTipoCursado(rs.getString("tipo_cursado"));
                    mc.setEstado(rs.getString("estado"));
                    mc.setNotaFinal(rs.getBigDecimal("nota_final"));
                    mc.setCodigoCurso(rs.getString("codigo_curso"));
                    mc.setNombreCurso(rs.getString("nombre_curso"));
                    mc.setCreditos(rs.getInt("creditos"));
                    mc.setHorasSemanales(rs.getInt("horas_semanales"));
                    mc.setSemestre(rs.getString("semestre"));
                    mc.setNombreDocente(rs.getString("nombre_docente"));
                    mc.setDniDocente(rs.getString("dni_docente"));
                    mc.setEspecialidadDocente(rs.getString("especialidad_docente"));
                    lista.add(mc);
                }
            }
        }
        return lista;
    }

    public void registrarCursosMatricula(int idMatricula, List<MatriculaCurso> cursos, Connection con) throws SQLException {
        if (cursos == null || cursos.isEmpty()) return;
        String sql = "INSERT INTO dbo.matricula_curso (id_matricula, id_curso, id_docente, tipo_cursado, estado) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (MatriculaCurso c : cursos) {
                ps.setInt(1, idMatricula);
                ps.setInt(2, c.getIdCurso());
                if (c.getIdDocente() != null && c.getIdDocente() > 0) {
                    ps.setInt(3, c.getIdDocente());
                } else {
                    ps.setNull(3, Types.INTEGER);
                }
                ps.setString(4, c.getTipoCursado() != null ? c.getTipoCursado() : "Regular");
                ps.setString(5, c.getEstado() != null ? c.getEstado() : "Matriculado");
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Curso mapear(ResultSet rs) throws SQLException {
        Curso c = new Curso();
        c.setIdCurso(rs.getInt("id_curso"));
        c.setCodigo(rs.getString("codigo"));
        c.setNombre(rs.getString("nombre"));
        c.setCreditos(rs.getInt("creditos"));
        c.setHorasSemanales(rs.getInt("horas_semanales"));
        c.setSemestre(rs.getString("semestre"));
        // ciclo: columna nueva, puede no existir en BD aún antes de migrar
        try { c.setCiclo(rs.getString("ciclo")); } catch (SQLException ignored) { c.setCiclo("Ambos"); }
        c.setIdPrograma(rs.getInt("id_programa"));

        // id_modulo_formativo (nulable)
        try {
            int modId = rs.getInt("id_modulo_formativo");
            c.setIdModuloFormativo(rs.wasNull() ? null : modId);
        } catch (SQLException ignored) {
            c.setIdModuloFormativo(null);
        }
        try { c.setNombreModulo(rs.getString("nombre_modulo")); } catch (SQLException ignored) {}
        try { c.setCodigoModulo(rs.getString("codigo_modulo")); } catch (SQLException ignored) {}

        int docId = rs.getInt("id_docente");
        c.setIdDocente(rs.wasNull() ? null : docId);
        int perId = rs.getInt("id_periodo");
        c.setIdPeriodo(rs.wasNull() ? null : perId);
        c.setEstado(rs.getBoolean("estado"));

        c.setNombrePrograma(rs.getString("nombre_programa"));
        c.setNombreDocente(rs.getString("nombre_docente"));
        c.setDniDocente(rs.getString("dni_docente"));
        c.setCodigoPeriodo(rs.getString("codigo_periodo"));
        c.setTotalEstudiantes(rs.getInt("total_estudiantes"));
        return c;
    }

    // ── Nuevos métodos para ciclo y módulo formativo ─────────────────────────

    /**
     * Lista cursos de un programa filtrados por ciclo.
     * ciclo puede ser 'Auxiliar Técnico', 'Técnico' o 'Ambos' (incluye todos).
     */
    public List<Curso> listarPorProgramaYCiclo(int idPrograma, String ciclo) throws SQLException {
        boolean todosLosCiclos = ciclo == null || ciclo.isBlank() || "Ambos".equalsIgnoreCase(ciclo.trim());
        String sql = "SELECT c.id_curso, c.codigo, c.nombre, c.creditos, c.horas_semanales, c.semestre, " +
                     "ISNULL(c.ciclo, 'Ambos') AS ciclo, " +
                     "c.id_programa, c.id_modulo_formativo, c.id_docente, c.id_periodo, c.estado, " +
                     "p.nombre AS nombre_programa, " +
                     "mf.nombre AS nombre_modulo, mf.codigo AS codigo_modulo, " +
                     "(d.nombre + ' ' + d.apellido) AS nombre_docente, d.dni AS dni_docente, " +
                     "per.codigo AS codigo_periodo, " +
                     "(SELECT COUNT(1) FROM dbo.matricula_curso mc WHERE mc.id_curso = c.id_curso) AS total_estudiantes " +
                     "FROM dbo.curso c " +
                     "INNER JOIN dbo.programa p ON c.id_programa = p.id_programa " +
                     "LEFT JOIN dbo.modulo_formativo mf ON c.id_modulo_formativo = mf.id_modulo_formativo " +
                     "LEFT JOIN dbo.docente d ON c.id_docente = d.id_docente " +
                     "LEFT JOIN dbo.periodo_academico per ON c.id_periodo = per.id_periodo " +
                     "WHERE c.id_programa = ? AND c.estado = 1 " +
                     (todosLosCiclos ? "" : "AND ISNULL(c.ciclo,'Ambos') IN (?, 'Ambos') ") +
                     "ORDER BY ISNULL(c.ciclo,'Ambos'), c.semestre, c.codigo";
        List<Curso> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            if (!todosLosCiclos) ps.setString(2, ciclo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Lista cursos asociados a un módulo formativo específico. */
    public List<Curso> listarPorModulo(int idModuloFormativo) throws SQLException {
        String sql = "SELECT c.id_curso, c.codigo, c.nombre, c.creditos, c.horas_semanales, c.semestre, " +
                     "ISNULL(c.ciclo, 'Ambos') AS ciclo, " +
                     "c.id_programa, c.id_modulo_formativo, c.id_docente, c.id_periodo, c.estado, " +
                     "p.nombre AS nombre_programa, " +
                     "mf.nombre AS nombre_modulo, mf.codigo AS codigo_modulo, " +
                     "(d.nombre + ' ' + d.apellido) AS nombre_docente, d.dni AS dni_docente, " +
                     "per.codigo AS codigo_periodo, " +
                     "(SELECT COUNT(1) FROM dbo.matricula_curso mc WHERE mc.id_curso = c.id_curso) AS total_estudiantes " +
                     "FROM dbo.curso c " +
                     "INNER JOIN dbo.programa p ON c.id_programa = p.id_programa " +
                     "LEFT JOIN dbo.modulo_formativo mf ON c.id_modulo_formativo = mf.id_modulo_formativo " +
                     "LEFT JOIN dbo.docente d ON c.id_docente = d.id_docente " +
                     "LEFT JOIN dbo.periodo_academico per ON c.id_periodo = per.id_periodo " +
                     "WHERE c.id_modulo_formativo = ? AND c.estado = 1 " +
                     "ORDER BY c.semestre, c.codigo";
        List<Curso> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idModuloFormativo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Verifica si ya existe un curso con el mismo código dentro del mismo programa+ciclo.
     * Excluye el propio registro cuando se edita (idExcluir > 0).
     */
    public boolean existeCursoEnProgramaCiclo(int idPrograma, String ciclo, String codigo, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.curso " +
                     "WHERE id_programa = ? AND ISNULL(ciclo,'Ambos') = ? AND UPPER(LTRIM(RTRIM(codigo))) = UPPER(LTRIM(RTRIM(?))) " +
                     (idExcluir > 0 ? "AND id_curso <> ?" : "");
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            ps.setString(2, ciclo != null ? ciclo : "Ambos");
            ps.setString(3, codigo);
            if (idExcluir > 0) ps.setInt(4, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Verifica si ya existe un curso con el mismo nombre dentro del mismo programa+ciclo.
     * Excluye el propio registro cuando se edita (idExcluir > 0).
     */
    public boolean existeNombreEnProgramaCiclo(int idPrograma, String ciclo, String nombre, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.curso " +
                     "WHERE id_programa = ? AND ISNULL(ciclo,'Ambos') = ? AND LOWER(LTRIM(RTRIM(nombre))) = LOWER(LTRIM(RTRIM(?))) " +
                     (idExcluir > 0 ? "AND id_curso <> ?" : "");
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            ps.setString(2, ciclo != null ? ciclo : "Ambos");
            ps.setString(3, nombre);
            if (idExcluir > 0) ps.setInt(4, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Desactiva un curso (borrado lógico). Solo si no tiene matrículas asociadas. */
    public boolean desactivar(int idCurso) throws SQLException {
        String sql = "UPDATE dbo.curso SET estado = 0 WHERE id_curso = ? " +
                     "AND NOT EXISTS (SELECT 1 FROM dbo.matricula_curso mc WHERE mc.id_curso = ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCurso);
            ps.setInt(2, idCurso);
            return ps.executeUpdate() > 0;
        }
    }
}
