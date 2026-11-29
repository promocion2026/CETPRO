package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Estudiante;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestión integral de Estudiantes, consultas académicas y
 * exportaciones.
 */
public class EstudianteDAO {

    public int guardar(Estudiante e) throws SQLException {
        String codEst = (e.getCodigoEstudiante() != null && !e.getCodigoEstudiante().isBlank())
                ? e.getCodigoEstudiante()
                : "EST-" + LocalDate.now().getYear() + "-"
                        + (e.getNumeroDocumento() != null ? e.getNumeroDocumento() : "0000");

        String sql = "INSERT INTO dbo.estudiante (codigo_estudiante, id_usuario, tipo_documento, numero_documento, nombres, "
                +
                "apellido_paterno, apellido_materno, fecha_nacimiento, edad, sexo, telefono, email, " +
                "direccion, distrito, provincia, departamento, avatar, apoderado_nombres, apoderado_parentesco, apoderado_telefono, estado) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, codEst);

            if (e.getIdUsuario() > 0)
                ps.setInt(2, e.getIdUsuario());
            else
                ps.setNull(2, Types.INTEGER);

            ps.setString(3, e.getTipoDocumento() != null ? e.getTipoDocumento() : "DNI");
            ps.setString(4, e.getNumeroDocumento());
            ps.setString(5, e.getNombres());
            ps.setString(6, e.getApellidoPaterno());
            ps.setString(7, e.getApellidoMaterno());

            if (e.getFechaNacimiento() != null)
                ps.setDate(8, Date.valueOf(e.getFechaNacimiento()));
            else
                ps.setDate(8, Date.valueOf(LocalDate.of(2000, 1, 1)));

            ps.setInt(9, e.getEdad());
            ps.setString(10, e.getSexo() != null ? e.getSexo() : "No especificado");
            ps.setString(11, e.getTelefono() != null ? e.getTelefono() : "");
            ps.setString(12, e.getEmail() != null ? e.getEmail() : "");
            ps.setString(13, e.getDireccion() != null ? e.getDireccion() : "Huancayo");
            ps.setString(14, e.getDistrito() != null ? e.getDistrito() : "Huancayo");
            ps.setString(15, e.getProvincia() != null ? e.getProvincia() : "Huancayo");
            ps.setString(16, e.getDepartamento() != null ? e.getDepartamento() : "Junín");
            ps.setString(17, e.getAvatar() != null ? e.getAvatar() : "sofia.svg");
            ps.setString(18, e.getApoderadoNombres() != null ? e.getApoderadoNombres() : "");
            ps.setString(19, e.getApoderadoParentesco() != null ? e.getApoderadoParentesco() : "");
            ps.setString(20, e.getApoderadoTelefono() != null ? e.getApoderadoTelefono() : "");
            ps.setBoolean(21, e.isEstado());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        e.setIdEstudiante(gk.getInt(1));
                        e.setCodigoEstudiante(codEst);

                        // Sincronizar también con dbo.persona si no existe
                        try (PreparedStatement psPer = con.prepareStatement(
                                "IF NOT EXISTS (SELECT 1 FROM dbo.persona WHERE dni = ?) " +
                                        "INSERT INTO dbo.persona (nombre, apellido, dni, telefono, estado, fecha_registro) "
                                        +
                                        "VALUES (?, ?, ?, ?, 1, SYSDATETIME())")) {
                            psPer.setString(1, e.getNumeroDocumento());
                            psPer.setString(2, e.getNombres());
                            String ape = (e.getApellidoPaterno() + " "
                                    + (e.getApellidoMaterno() != null ? e.getApellidoMaterno() : "")).trim();
                            psPer.setString(3, ape);
                            psPer.setString(4, e.getNumeroDocumento());
                            psPer.setString(5, e.getTelefono() != null ? e.getTelefono() : "");
                            psPer.executeUpdate();
                        } catch (Exception ignoredPer) {
                        }

                        return e.getIdEstudiante();
                    }
                }
            }
            return 0;
        }
    }

    public boolean actualizar(Estudiante e) throws SQLException {
        String sql = "UPDATE dbo.estudiante SET tipo_documento = ?, numero_documento = ?, nombres = ?, " +
                "apellido_paterno = ?, apellido_materno = ?, fecha_nacimiento = ?, edad = ?, sexo = ?, " +
                "telefono = ?, email = ?, direccion = ?, distrito = ?, provincia = ?, departamento = ?, " +
                "avatar = ?, apoderado_nombres = ?, apoderado_parentesco = ?, apoderado_telefono = ?, estado = ? " +
                "WHERE id_estudiante = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getTipoDocumento() != null ? e.getTipoDocumento() : "DNI");
            ps.setString(2, e.getNumeroDocumento());
            ps.setString(3, e.getNombres());
            ps.setString(4, e.getApellidoPaterno());
            ps.setString(5, e.getApellidoMaterno());
            if (e.getFechaNacimiento() != null)
                ps.setDate(6, Date.valueOf(e.getFechaNacimiento()));
            else
                ps.setDate(6, Date.valueOf(LocalDate.of(2000, 1, 1)));
            ps.setInt(7, e.getEdad());
            ps.setString(8, e.getSexo() != null ? e.getSexo() : "No especificado");
            ps.setString(9, e.getTelefono() != null ? e.getTelefono() : "");
            ps.setString(10, e.getEmail() != null ? e.getEmail() : "");
            ps.setString(11, e.getDireccion() != null ? e.getDireccion() : "Huancayo");
            ps.setString(12, e.getDistrito() != null ? e.getDistrito() : "Huancayo");
            ps.setString(13, e.getProvincia() != null ? e.getProvincia() : "Huancayo");
            ps.setString(14, e.getDepartamento() != null ? e.getDepartamento() : "Junín");
            ps.setString(15, e.getAvatar() != null ? e.getAvatar() : "sofia.svg");
            ps.setString(16, e.getApoderadoNombres());
            ps.setString(17, e.getApoderadoParentesco());
            ps.setString(18, e.getApoderadoTelefono());
            ps.setBoolean(19, e.isEstado());
            ps.setInt(20, e.getIdEstudiante());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Estudiante> listarTodos() throws SQLException {
        String sql = "SELECT e.*, " +
                "(SELECT COUNT(1) FROM dbo.matricula m WHERE m.id_estudiante = e.id_estudiante) AS total_matriculas, " +
                "(SELECT TOP 1 prog.nombre FROM dbo.matricula m JOIN dbo.programa prog ON m.id_programa = prog.id_programa WHERE m.id_estudiante = e.id_estudiante ORDER BY m.id_matricula DESC) AS programa_actual "
                +
                "FROM dbo.estudiante e " +
                "ORDER BY e.id_estudiante DESC";

        List<Estudiante> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Estudiante buscarPorId(int idEstudiante) throws SQLException {
        String sql = "SELECT e.*, " +
                "(SELECT COUNT(1) FROM dbo.matricula m WHERE m.id_estudiante = e.id_estudiante) AS total_matriculas, " +
                "(SELECT TOP 1 prog.nombre FROM dbo.matricula m JOIN dbo.programa prog ON m.id_programa = prog.id_programa WHERE m.id_estudiante = e.id_estudiante ORDER BY m.id_matricula DESC) AS programa_actual "
                +
                "FROM dbo.estudiante e WHERE e.id_estudiante = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    public List<Estudiante> buscarPorTermino(String termino) throws SQLException {
        if (termino == null || termino.isBlank())
            return new ArrayList<>();
        String query = "%" + termino.trim() + "%";
        String sql = "SELECT e.*, " +
                "(SELECT COUNT(1) FROM dbo.matricula m WHERE m.id_estudiante = e.id_estudiante) AS total_matriculas, " +
                "(SELECT TOP 1 prog.nombre FROM dbo.matricula m JOIN dbo.programa prog ON m.id_programa = prog.id_programa WHERE m.id_estudiante = e.id_estudiante ORDER BY m.id_matricula DESC) AS programa_actual "
                +
                "FROM dbo.estudiante e " +
                "WHERE e.numero_documento LIKE ? " +
                "   OR e.nombres LIKE ? " +
                "   OR e.apellido_paterno LIKE ? " +
                "   OR e.apellido_materno LIKE ? " +
                "   OR (e.nombres + ' ' + e.apellido_paterno) LIKE ? " +
                "ORDER BY e.id_estudiante DESC";

        List<Estudiante> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, query);
            ps.setString(2, query);
            ps.setString(3, query);
            ps.setString(4, query);
            ps.setString(5, query);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Estudiante buscarPorDni(String dni) throws SQLException {
        String sql = "SELECT e.*, " +
                "(SELECT COUNT(1) FROM dbo.matricula m WHERE m.id_estudiante = e.id_estudiante) AS total_matriculas " +
                "FROM dbo.estudiante e WHERE e.numero_documento = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    /**
     * Consulta con filtros múltiples para Organización Académica y Exportación a
     * Excel.
     */
    public List<Estudiante> listarConFiltrosAvanzados(
            Integer idPrograma,
            Integer anioAcademico,
            Integer idPeriodo,
            Integer idCurso,
            Integer idDocente,
            String estadoEstudiante) throws SQLException {

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT e.*, ")
                .append("(SELECT COUNT(1) FROM dbo.matricula mCount WHERE mCount.id_estudiante = e.id_estudiante) AS total_matriculas ")
                .append("FROM dbo.estudiante e ")
                .append("LEFT JOIN dbo.matricula m ON e.id_estudiante = m.id_estudiante ")
                .append("LEFT JOIN dbo.periodo_academico per ON m.id_periodo = per.id_periodo ")
                .append("LEFT JOIN dbo.matricula_curso mc ON m.id_matricula = mc.id_matricula ")
                .append("LEFT JOIN dbo.curso c ON mc.id_curso = c.id_curso ")
                .append("WHERE 1=1 ");

        List<Object> parametros = new ArrayList<>();

        if (idPrograma != null && idPrograma > 0) {
            sql.append("AND m.id_programa = ? ");
            parametros.add(idPrograma);
        }

        if (anioAcademico != null && anioAcademico > 0) {
            sql.append("AND ISNULL(per.anio_academico, YEAR(per.fecha_inicio)) = ? ");
            parametros.add(anioAcademico);
        }

        if (idPeriodo != null && idPeriodo > 0) {
            sql.append("AND m.id_periodo = ? ");
            parametros.add(idPeriodo);
        }

        if (idCurso != null && idCurso > 0) {
            sql.append("AND mc.id_curso = ? ");
            parametros.add(idCurso);
        }

        if (idDocente != null && idDocente > 0) {
            sql.append("AND c.id_docente = ? ");
            parametros.add(idDocente);
        }

        if (estadoEstudiante != null && !estadoEstudiante.isBlank() && !"todos".equalsIgnoreCase(estadoEstudiante)) {
            if ("activo".equalsIgnoreCase(estadoEstudiante) || "1".equals(estadoEstudiante)) {
                sql.append("AND e.estado = 1 ");
            } else if ("inactivo".equalsIgnoreCase(estadoEstudiante) || "0".equals(estadoEstudiante)) {
                sql.append("AND e.estado = 0 ");
            } else {
                sql.append("AND m.estado = ? ");
                parametros.add(estadoEstudiante);
            }
        }

        sql.append("ORDER BY e.apellido_paterno, e.apellido_materno, e.nombres");

        List<Estudiante> resultado = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(mapear(rs));
                }
            }
        }
        return resultado;
    }

    public int contarEstudiantes() throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.estudiante WHERE estado = 1";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Estudiante mapear(ResultSet rs) throws SQLException {
        Estudiante e = new Estudiante();
        e.setIdEstudiante(rs.getInt("id_estudiante"));
        int uid = rs.getInt("id_usuario");
        e.setIdUsuario(rs.wasNull() ? 0 : uid);
        e.setTipoDocumento(rs.getString("tipo_documento"));
        e.setNumeroDocumento(rs.getString("numero_documento"));
        e.setNombres(rs.getString("nombres"));
        e.setApellidoPaterno(rs.getString("apellido_paterno"));
        e.setApellidoMaterno(rs.getString("apellido_materno"));

        Date fn = rs.getDate("fecha_nacimiento");
        if (fn != null)
            e.setFechaNacimiento(fn.toLocalDate());

        e.setSexo(rs.getString("sexo"));
        e.setTelefono(rs.getString("telefono"));
        e.setEmail(rs.getString("email"));
        e.setDireccion(rs.getString("direccion"));
        e.setDistrito(rs.getString("distrito"));
        e.setProvincia(rs.getString("provincia"));
        e.setDepartamento(rs.getString("departamento"));
        e.setAvatar(rs.getString("avatar"));
        e.setEstado(rs.getBoolean("estado"));

        Timestamp fr = rs.getTimestamp("fecha_registro");
        if (fr != null)
            e.setFechaRegistro(fr.toLocalDateTime());

        try {
            e.setCodigoEstudiante(rs.getString("codigo_estudiante"));
        } catch (SQLException ignored) {
        }
        try {
            e.setEdad(rs.getInt("edad"));
        } catch (SQLException ignored) {
        }
        try {
            e.setApoderadoNombres(rs.getString("apoderado_nombres"));
        } catch (SQLException ignored) {
        }
        try {
            e.setApoderadoParentesco(rs.getString("apoderado_parentesco"));
        } catch (SQLException ignored) {
        }
        try {
            e.setApoderadoTelefono(rs.getString("apoderado_telefono"));
        } catch (SQLException ignored) {
        }

        try {
            e.setTotalMatriculas(rs.getInt("total_matriculas"));
        } catch (SQLException ignored) {
        }
        try {
            e.setProgramaActual(rs.getString("programa_actual"));
        } catch (SQLException ignored) {
        }

        return e;
    }

}