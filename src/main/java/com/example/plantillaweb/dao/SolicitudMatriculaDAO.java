package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.MatriculaCurso;
import com.example.plantillaweb.model.SolicitudMatricula;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para gestión de Solicitudes de Matrícula e Inscripciones Oficiales.
 */
public class SolicitudMatriculaDAO {

    public String generarCodigoSolicitud() {
        return "SOL-" + java.time.Year.now().getValue() + "-"
                + String.format("%04d", (int) (System.currentTimeMillis() % 10000));
    }

    public String generarCodigoMatricula() {
        return "MAT-" + java.time.Year.now().getValue() + "-"
                + String.format("%04d", (int) (System.currentTimeMillis() % 10000));
    }

    public String generarCodigoPago() {
        return "PAG-" + java.time.Year.now().getValue() + "-"
                + String.format("%04d", (int) (System.currentTimeMillis() % 10000));
    }

    /**
     * Registra la solicitud y la matrícula oficial en una sola transacción segura
     * (Versión compatible).
     */
    public boolean guardarMatriculaCompleta(
            int idEstudiante,
            int idPrograma,
            int idPeriodo,
            int idTurnoPrograma,
            String tipoMatricula,
            int cursosJalados,
            String montoStr,
            String medioPago,
            String codigoOperacion,
            String estado,
            String observaciones,
            String fotoCarnet,
            String cursosSeleccionadosTexto,
            int idUsuarioRegistro) throws SQLException {

        int idGenerado = registrarMatriculaAvanzada(
                idEstudiante,
                idPrograma,
                idPeriodo,
                idTurnoPrograma,
                tipoMatricula,
                "Técnico",
                "Presencial",
                "Mañana",
                null,
                cursosJalados,
                montoStr,
                "0.00",
                medioPago,
                codigoOperacion,
                "Pagado",
                estado != null ? estado : "Matriculada",
                observaciones,
                fotoCarnet,
                cursosSeleccionadosTexto,
                idUsuarioRegistro);

        return idGenerado > 0;
    }

    /**
     * Registro avanzado de matrícula con soporte de ciclo, modalidad, docente
     * responsable y estado institucional.
     */
    public int registrarMatriculaAvanzada(
            int idEstudiante,
            int idPrograma,
            int idPeriodo,
            int idTurnoPrograma,
            String tipoMatricula,
            String ciclo,
            String modalidad,
            String turno,
            Integer idDocente,
            int cursosJalados,
            String montoStr,
            String descuentoStr,
            String medioPago,
            String codigoOperacion,
            String estadoPago,
            String estadoMatricula,
            String observaciones,
            String fotoCarnet,
            String cursosSeleccionadosTexto,
            int idUsuarioRegistro) throws SQLException {
        return registrarMatriculaAvanzada(idEstudiante, idPrograma, idPeriodo, idTurnoPrograma,
                tipoMatricula, ciclo, modalidad, turno, idDocente, cursosJalados, montoStr,
                descuentoStr, medioPago, codigoOperacion, estadoPago, estadoMatricula,
                observaciones, fotoCarnet, null, cursosSeleccionadosTexto, idUsuarioRegistro);
    }

    public int registrarMatriculaAvanzada(
            int idEstudiante,
            int idPrograma,
            int idPeriodo,
            int idTurnoPrograma,
            String tipoMatricula,
            String ciclo,
            String modalidad,
            String turno,
            Integer idDocente,
            int cursosJalados,
            String montoStr,
            String descuentoStr,
            String medioPago,
            String codigoOperacion,
            String estadoPago,
            String estadoMatricula,
            String observaciones,
            String fotoCarnet,
            List<MatriculaCurso> cursosDetallados,
            String cursosSeleccionadosTexto,
            int idUsuarioRegistro) throws SQLException {

        String sqlSolicitud = "INSERT INTO dbo.solicitud_matricula " +
                "(codigo_solicitud, id_estudiante, id_programa, id_periodo, id_turno_programa, estado_solicitud, estado_documental, estado_pago, observacion) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlMatricula = "INSERT INTO dbo.matricula " +
                "(codigo_matricula, id_solicitud, id_estudiante, id_programa, id_periodo, id_turno_programa, " +
                " tipo_matricula, cursos_recuperacion, estado, id_usuario_registro, observaciones, foto_carnet, " +
                " ciclo, modalidad, turno, id_docente, descuento, total_pagar, estado_pago) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlCurso = "INSERT INTO dbo.matricula_curso (id_matricula, id_curso, id_docente, tipo_cursado, estado) VALUES (?, ?, ?, ?, ?)";
        String sqlActualizarDocenteCurso = "UPDATE dbo.curso SET id_docente = ? WHERE id_curso = ? AND (id_docente IS NULL OR id_docente <> ?)";

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                // 1. Guardar solicitud
                int idSolicitudGenerada;
                String codSol = generarCodigoSolicitud();
                try (PreparedStatement psSol = con.prepareStatement(sqlSolicitud, Statement.RETURN_GENERATED_KEYS)) {
                    psSol.setString(1, codSol);
                    psSol.setInt(2, idEstudiante);
                    psSol.setInt(3, idPrograma);
                    psSol.setInt(4, idPeriodo);
                    psSol.setInt(5, idTurnoPrograma > 0 ? idTurnoPrograma : 1);
                    psSol.setString(6, estadoMatricula != null ? estadoMatricula : "Matriculada");
                    psSol.setString(7, "Validado");
                    psSol.setString(8, estadoPago != null ? estadoPago : "Confirmado");
                    psSol.setString(9, observaciones);
                    psSol.executeUpdate();

                    try (ResultSet gk = psSol.getGeneratedKeys()) {
                        if (gk.next())
                            idSolicitudGenerada = gk.getInt(1);
                        else
                            throw new SQLException("No se pudo obtener el ID de solicitud generado.");
                    }
                }

                // 2. Guardar matrícula
                int idMatriculaGenerada;
                String codMat = generarCodigoMatricula();
                BigDecimal montoNum = parseMonto(montoStr);
                BigDecimal descNum = parseMonto(descuentoStr != null ? descuentoStr : "0.00");
                BigDecimal totalPagar = montoNum.subtract(descNum);
                if (totalPagar.compareTo(BigDecimal.ZERO) < 0)
                    totalPagar = BigDecimal.ZERO;

                try (PreparedStatement psMat = con.prepareStatement(sqlMatricula, Statement.RETURN_GENERATED_KEYS)) {
                    psMat.setString(1, codMat);
                    psMat.setInt(2, idSolicitudGenerada);
                    psMat.setInt(3, idEstudiante);
                    psMat.setInt(4, idPrograma);
                    psMat.setInt(5, idPeriodo);
                    psMat.setInt(6, idTurnoPrograma > 0 ? idTurnoPrograma : 1);
                    psMat.setString(7, tipoMatricula != null ? tipoMatricula : "Primer Ingreso");
                    psMat.setInt(8, cursosJalados);
                    psMat.setString(9, estadoMatricula != null ? estadoMatricula : "Matriculada");
                    psMat.setInt(10, idUsuarioRegistro > 0 ? idUsuarioRegistro : 1);
                    psMat.setString(11, observaciones);
                    psMat.setString(12, fotoCarnet);
                    psMat.setString(13, ciclo != null ? ciclo : "Técnico");
                    psMat.setString(14, modalidad != null ? modalidad : "Presencial");
                    psMat.setString(15, turno != null ? turno : "Mañana");

                    if (idDocente != null && idDocente > 0)
                        psMat.setInt(16, idDocente);
                    else
                        psMat.setNull(16, Types.INTEGER);

                    psMat.setBigDecimal(17, descNum);
                    psMat.setBigDecimal(18, totalPagar);
                    psMat.setString(19, estadoPago != null ? estadoPago : "Pendiente");

                    psMat.executeUpdate();

                    try (ResultSet gk = psMat.getGeneratedKeys()) {
                        if (gk.next())
                            idMatriculaGenerada = gk.getInt(1);
                        else
                            throw new SQLException("No se pudo obtener el ID de matrícula generado.");
                    }
                }

                // 3. Vincular cursos y asignar profesores responsables
                if (cursosDetallados != null && !cursosDetallados.isEmpty()) {
                    for (MatriculaCurso mc : cursosDetallados) {
                        try (PreparedStatement psCur = con.prepareStatement(sqlCurso)) {
                            psCur.setInt(1, idMatriculaGenerada);
                            psCur.setInt(2, mc.getIdCurso());
                            if (mc.getIdDocente() != null && mc.getIdDocente() > 0) {
                                psCur.setInt(3, mc.getIdDocente());
                            } else {
                                psCur.setNull(3, Types.INTEGER);
                            }
                            psCur.setString(4, mc.getTipoCursado() != null ? mc.getTipoCursado() : "Regular");
                            psCur.setString(5, "Matriculado");
                            psCur.executeUpdate();
                        }
                        // Actualizar docente en catálogo del curso si corresponde
                        if (mc.getIdDocente() != null && mc.getIdDocente() > 0) {
                            try (PreparedStatement psDocCur = con.prepareStatement(sqlActualizarDocenteCurso)) {
                                psDocCur.setInt(1, mc.getIdDocente());
                                psDocCur.setInt(2, mc.getIdCurso());
                                psDocCur.setInt(3, mc.getIdDocente());
                                psDocCur.executeUpdate();
                            }
                        }
                    }
                } else if (cursosSeleccionadosTexto != null && !cursosSeleccionadosTexto.isBlank()) {
                    String[] cods = cursosSeleccionadosTexto.split(",");
                    for (String c : cods) {
                        String codLimpio = c.trim();
                        if (codLimpio.isEmpty())
                            continue;
                        Integer idCurso = buscarIdCursoPorCodigoONombre(con, codLimpio);
                        if (idCurso != null) {
                            try (PreparedStatement psCur = con.prepareStatement(sqlCurso)) {
                                psCur.setInt(1, idMatriculaGenerada);
                                psCur.setInt(2, idCurso);
                                if (idDocente != null && idDocente > 0) {
                                    psCur.setInt(3, idDocente);
                                } else {
                                    psCur.setNull(3, Types.INTEGER);
                                }
                                psCur.setString(4, cursosJalados > 0 ? "Recuperacion" : "Regular");
                                psCur.setString(5, "Matriculado");
                                psCur.executeUpdate();
                            }
                        }
                    }
                }

                // 4. Registrar pago si monto > 0
                if (totalPagar.compareTo(BigDecimal.ZERO) > 0) {
                    String sqlPago = "INSERT INTO dbo.pago (codigo_pago, id_solicitud, id_matricula, concepto, monto, fecha_pago, medio_pago, codigo_operacion, estado) "
                            +
                            "VALUES (?, ?, ?, 'Matrícula Institucional', ?, CAST(SYSDATETIME() AS DATE), ?, ?, ?)";
                    try (PreparedStatement psPago = con.prepareStatement(sqlPago)) {
                        psPago.setString(1, generarCodigoPago());
                        psPago.setInt(2, idSolicitudGenerada);
                        psPago.setInt(3, idMatriculaGenerada);
                        psPago.setBigDecimal(4, totalPagar);
                        psPago.setString(5, medioPago != null ? medioPago : "Efectivo en Caja");
                        psPago.setString(6, codigoOperacion != null && !codigoOperacion.isBlank() ? codigoOperacion
                                : "OP-" + System.currentTimeMillis());
                        psPago.setString(7, estadoPago != null ? estadoPago : "Pagado");
                        psPago.executeUpdate();
                    }
                }

                con.commit();
                return idMatriculaGenerada;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private Integer buscarIdCursoPorCodigoONombre(Connection con, String texto) throws SQLException {
        String sql = "SELECT TOP 1 id_curso FROM dbo.curso WHERE codigo = ? OR nombre LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, texto);
            ps.setString(2, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        }
        return null;
    }

    private BigDecimal parseMonto(String montoStr) {
        try {
            String limpio = montoStr.replaceAll("[^0-9.]", "").trim();
            if (limpio.isEmpty())
                return BigDecimal.valueOf(300.00);
            return new BigDecimal(limpio);
        } catch (Exception e) {
            return BigDecimal.valueOf(300.00);
        }
    }

    public List<SolicitudMatricula> listar(String filtroNombre, String filtroEstado, int pagina, int registrosPorPagina)
            throws SQLException {
        List<SolicitudMatricula> todas = listarMatriculasCompletas();
        List<SolicitudMatricula> filtradas = new ArrayList<>();

        String fn = (filtroNombre != null) ? filtroNombre.trim().toLowerCase() : "";
        String fe = (filtroEstado != null) ? filtroEstado.trim().toLowerCase() : "";

        for (SolicitudMatricula s : todas) {
            boolean coincideNombre = fn.isEmpty() ||
                    (s.getNombreEstudiante() != null && s.getNombreEstudiante().toLowerCase().contains(fn)) ||
                    (s.getCodigoSolicitud() != null && s.getCodigoSolicitud().toLowerCase().contains(fn));

            boolean coincideEstado = fe.isEmpty() ||
                    (s.getEstadoSolicitud() != null && s.getEstadoSolicitud().toLowerCase().contains(fe));

            if (coincideNombre && coincideEstado) {
                filtradas.add(s);
            }
        }

        // Paginación en memoria
        int desde = Math.max(pagina - 1, 0) * registrosPorPagina;
        if (desde >= filtradas.size())
            return new ArrayList<>();
        int hasta = Math.min(desde + registrosPorPagina, filtradas.size());
        return filtradas.subList(desde, hasta);
    }

    public List<SolicitudMatricula> listarMatriculasCompletas() throws SQLException {
        String sql = "SELECT m.id_matricula, m.codigo_matricula, m.fecha_matricula, m.estado AS estado_matricula, " +
                "m.tipo_matricula, m.cursos_recuperacion, m.foto_carnet, " +
                "e.id_estudiante, (e.nombres + ' ' + e.apellido_paterno + ' ' + e.apellido_materno) AS nombre_estudiante, "
                +
                "e.numero_documento, e.avatar, " +
                "p.id_programa, p.nombre AS nombre_programa, " +
                "per.id_periodo, per.codigo AS codigo_periodo, " +
                "ISNULL((SELECT TOP 1 pa.monto FROM dbo.pago pa WHERE pa.id_solicitud = m.id_solicitud), 300.00) AS monto_pago "
                +
                "FROM dbo.matricula m " +
                "INNER JOIN dbo.estudiante e ON m.id_estudiante = e.id_estudiante " +
                "INNER JOIN dbo.programa p ON m.id_programa = p.id_programa " +
                "INNER JOIN dbo.periodo_academico per ON m.id_periodo = per.id_periodo " +
                "ORDER BY m.id_matricula DESC";

        List<SolicitudMatricula> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SolicitudMatricula sm = new SolicitudMatricula();
                sm.setIdMatricula(rs.getInt("id_matricula"));
                sm.setCodigoSolicitud(rs.getString("codigo_matricula"));
                sm.setIdEstudiante(rs.getInt("id_estudiante"));
                sm.setNombreEstudiante(rs.getString("nombre_estudiante"));
                sm.setDocumentoEstudiante(rs.getString("numero_documento"));
                sm.setAvatarEstudiante(rs.getString("avatar"));

                sm.setIdPrograma(rs.getInt("id_programa"));
                sm.setNombrePrograma(rs.getString("nombre_programa"));

                sm.setIdPeriodo(rs.getInt("id_periodo"));
                sm.setNombrePeriodo(rs.getString("codigo_periodo"));

                sm.setEstadoSolicitud(rs.getString("estado_matricula"));
                BigDecimal montoBD = rs.getBigDecimal("monto_pago");
                sm.setMontoPago(montoBD != null ? montoBD.setScale(2).toPlainString() : "0.00");

                Timestamp fm = rs.getTimestamp("fecha_matricula");
                if (fm != null)
                    sm.setFechaSolicitud(fm.toLocalDateTime());

                lista.add(sm);
            }
        }
        return lista;
    }

    public int contarTotalMatriculas() throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.matricula";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public SolicitudMatricula obtenerMatriculaPorId(int idMatricula) throws SQLException {
        String sql = "SELECT m.id_matricula, m.codigo_matricula, m.fecha_matricula, m.estado AS estado_matricula, " +
                "m.tipo_matricula, m.cursos_recuperacion, m.foto_carnet, m.ciclo, m.modalidad, m.turno, " +
                "m.descuento, m.total_pagar, m.estado_pago, " +
                "e.id_estudiante, (e.nombres + ' ' + e.apellido_paterno + ' ' + e.apellido_materno) AS nombre_estudiante, "
                +
                "e.numero_documento, e.email, e.telefono, e.avatar, " +
                "p.id_programa, p.nombre AS nombre_programa, " +
                "per.id_periodo, per.codigo AS codigo_periodo, " +
                "ISNULL((SELECT TOP 1 pa.monto FROM dbo.pago pa WHERE pa.id_matricula = m.id_matricula), ISNULL(m.total_pagar, 300.00)) AS monto_pago, "
                +
                "ISNULL((SELECT TOP 1 pa.codigo_operacion FROM dbo.pago pa WHERE pa.id_matricula = m.id_matricula), 'OP-REGULAR') AS codigo_operacion, "
                +
                "ISNULL((SELECT TOP 1 pa.medio_pago FROM dbo.pago pa WHERE pa.id_matricula = m.id_matricula), 'Efectivo en Caja') AS medio_pago "
                +
                "FROM dbo.matricula m " +
                "INNER JOIN dbo.estudiante e ON m.id_estudiante = e.id_estudiante " +
                "INNER JOIN dbo.programa p ON m.id_programa = p.id_programa " +
                "INNER JOIN dbo.periodo_academico per ON m.id_periodo = per.id_periodo " +
                "WHERE m.id_matricula = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMatricula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SolicitudMatricula sm = new SolicitudMatricula();
                    sm.setIdMatricula(rs.getInt("id_matricula"));
                    sm.setCodigoSolicitud(rs.getString("codigo_matricula"));
                    sm.setIdEstudiante(rs.getInt("id_estudiante"));
                    sm.setNombreEstudiante(rs.getString("nombre_estudiante"));
                    sm.setDocumentoEstudiante(rs.getString("numero_documento"));
                    sm.setEmailEstudiante(rs.getString("email"));
                    sm.setTelefonoEstudiante(rs.getString("telefono"));
                    sm.setAvatarEstudiante(rs.getString("avatar"));
                    sm.setIdPrograma(rs.getInt("id_programa"));
                    sm.setNombrePrograma(rs.getString("nombre_programa"));
                    sm.setIdPeriodo(rs.getInt("id_periodo"));
                    sm.setNombrePeriodo(rs.getString("codigo_periodo"));
                    sm.setEstadoSolicitud(rs.getString("estado_matricula"));
                    sm.setTurno(rs.getString("turno"));
                    sm.setHorario(rs.getString("modalidad"));
                    BigDecimal montoBD2 = rs.getBigDecimal("monto_pago");
                    sm.setMontoPago(montoBD2 != null ? montoBD2.setScale(2).toPlainString() : "0.00");
                    sm.setCodigoOperacion(rs.getString("codigo_operacion"));
                    sm.setMedioPago(rs.getString("medio_pago"));
                    Timestamp fm = rs.getTimestamp("fecha_matricula");
                    if (fm != null)
                        sm.setFechaSolicitud(fm.toLocalDateTime());
                    return sm;
                }
            }
        }
        return null;
    }

    public List<SolicitudMatricula> obtenerHistorialPorEstudiante(int idEstudiante) throws SQLException {
        String sql = "SELECT m.id_matricula, m.codigo_matricula, m.fecha_matricula, m.estado AS estado_matricula, " +
                "m.tipo_matricula, m.cursos_recuperacion, m.foto_carnet, " +
                "e.id_estudiante, (e.nombres + ' ' + e.apellido_paterno + ' ' + e.apellido_materno) AS nombre_estudiante, "
                +
                "e.numero_documento, e.avatar, " +
                "p.id_programa, p.nombre AS nombre_programa, " +
                "per.id_periodo, per.codigo AS codigo_periodo, " +
                "ISNULL((SELECT TOP 1 pa.monto FROM dbo.pago pa WHERE pa.id_solicitud = m.id_solicitud), 300.00) AS monto_pago "
                +
                "FROM dbo.matricula m " +
                "INNER JOIN dbo.estudiante e ON m.id_estudiante = e.id_estudiante " +
                "INNER JOIN dbo.programa p ON m.id_programa = p.id_programa " +
                "INNER JOIN dbo.periodo_academico per ON m.id_periodo = per.id_periodo " +
                "WHERE m.id_estudiante = ? " +
                "ORDER BY m.id_matricula DESC";

        List<SolicitudMatricula> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SolicitudMatricula sm = new SolicitudMatricula();
                    sm.setIdMatricula(rs.getInt("id_matricula"));
                    sm.setCodigoSolicitud(rs.getString("codigo_matricula"));
                    sm.setIdEstudiante(rs.getInt("id_estudiante"));
                    sm.setNombreEstudiante(rs.getString("nombre_estudiante"));
                    sm.setDocumentoEstudiante(rs.getString("numero_documento"));
                    sm.setAvatarEstudiante(rs.getString("avatar"));
                    sm.setIdPrograma(rs.getInt("id_programa"));
                    sm.setNombrePrograma(rs.getString("nombre_programa"));
                    sm.setIdPeriodo(rs.getInt("id_periodo"));
                    sm.setNombrePeriodo(rs.getString("codigo_periodo"));
                    sm.setEstadoSolicitud(rs.getString("estado_matricula"));
                    BigDecimal montoBD3 = rs.getBigDecimal("monto_pago");
                    sm.setMontoPago(montoBD3 != null ? montoBD3.setScale(2).toPlainString() : "0.00");

                    Timestamp fm = rs.getTimestamp("fecha_matricula");
                    if (fm != null)
                        sm.setFechaSolicitud(fm.toLocalDateTime());
                    lista.add(sm);
                }
            }
        }
        return lista;
    }

    /**
     * Cuenta matrículas activas (estados: Activa, Matriculada, Completada).
     */
    public int contarMatriculasActivas() throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.matricula WHERE estado IN ('Activa','Matriculada','Completada')";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Cuenta matrículas pendientes (estados: Pendiente, En Proceso).
     */
    public int contarMatriculasPendientes() throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.matricula WHERE estado IN ('Pendiente','En Proceso')";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Suma el monto total recaudado desde dbo.pago (solo pagos válidos: Pagado o Confirmado).
     */
    public BigDecimal sumarMontoRecaudado() throws SQLException {
        String sql = "SELECT ISNULL(SUM(monto), 0) FROM dbo.pago WHERE estado IN ('Pagado','Confirmado')";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1).setScale(2) : BigDecimal.ZERO.setScale(2);
        }
    }

    /**
     * Cambia el estado de una matrícula existente.
     * @return true si se actualizó exactamente un registro.
     */
    public boolean cambiarEstadoMatricula(int idMatricula, String nuevoEstado) throws SQLException {
        String sql = "UPDATE dbo.matricula SET estado = ? WHERE id_matricula = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idMatricula);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Verifica si el estudiante ya tiene una matrícula vigente (no cancelada/retirada) en el período indicado.
     */
    public boolean existeMatriculaActivaEnPeriodo(int idEstudiante, int idPeriodo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.matricula WHERE id_estudiante = ? AND id_periodo = ? AND estado NOT IN ('Cancelada', 'Retirada')";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idPeriodo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Obtiene el id_solicitud y el estado actual de una matrícula para registrar historial_estado.
     * @return arreglo [String.valueOf(id_solicitud), estado] o null si no existe.
     */
    public String[] obtenerIdSolicitudYEstadoPorMatricula(int idMatricula) throws SQLException {
        String sql = "SELECT id_solicitud, estado FROM dbo.matricula WHERE id_matricula = ?";
        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMatricula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[] {
                        String.valueOf(rs.getInt("id_solicitud")),
                        rs.getString("estado")
                    };
                }
                return null;
            }
        }
    }
}
