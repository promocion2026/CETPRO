package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Pago;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos del módulo de Tesorería (tabla dbo.pago). */
public class PagoDAO {

    private static final String SELECT_BASE =
        "SELECT p.id_pago, p.codigo_pago, p.id_solicitud, p.id_matricula, p.concepto, p.monto, " +
        "       p.fecha_pago, p.medio_pago, p.codigo_operacion, p.comprobante_archivo, " +
        "       p.estado, p.id_usuario_valido, p.fecha_validacion, p.observacion, p.fecha_registro, " +
        "       (e.nombres + ' ' + e.apellido_paterno + ' ' + e.apellido_materno) AS nombre_estudiante, " +
        "       s.codigo_solicitud, " +
        "       (uv.nombres + ' ' + uv.apellidos) AS nombre_usuario_valido " +
        "FROM dbo.pago p " +
        "INNER JOIN dbo.solicitud_matricula s ON s.id_solicitud = p.id_solicitud " +
        "INNER JOIN dbo.estudiante e ON e.id_estudiante = s.id_estudiante " +
        "LEFT  JOIN dbo.usuario uv ON uv.id_usuario = p.id_usuario_valido ";

    private static Pago mapear(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        p.setIdPago(rs.getInt("id_pago"));
        p.setCodigoPago(rs.getString("codigo_pago"));
        p.setIdSolicitud(rs.getInt("id_solicitud"));
        int idMat = rs.getInt("id_matricula");
        if (!rs.wasNull()) p.setIdMatricula(idMat);
        p.setConcepto(rs.getString("concepto"));
        p.setMonto(rs.getBigDecimal("monto"));
        Date fp = rs.getDate("fecha_pago");
        if (fp != null) p.setFechaPago(fp.toLocalDate());
        p.setMedioPago(rs.getString("medio_pago"));
        p.setCodigoOperacion(rs.getString("codigo_operacion"));
        p.setComprobanteArchivo(rs.getString("comprobante_archivo"));
        p.setEstado(rs.getString("estado"));
        int idUsr = rs.getInt("id_usuario_valido");
        if (!rs.wasNull()) p.setIdUsuarioValido(idUsr);
        Timestamp fv = rs.getTimestamp("fecha_validacion");
        if (fv != null) p.setFechaValidacion(fv.toLocalDateTime());
        p.setObservacion(rs.getString("observacion"));
        Timestamp fr = rs.getTimestamp("fecha_registro");
        if (fr != null) p.setFechaRegistro(fr.toLocalDateTime());
        p.setNombreEstudiante(rs.getString("nombre_estudiante"));
        p.setCodigoSolicitud(rs.getString("codigo_solicitud"));
        p.setNombreUsuarioValido(rs.getString("nombre_usuario_valido"));
        return p;
    }

    /** Lista paginada de pagos con filtro de texto y estado. */
    public List<Pago> listar(String buscar, String estado, int pagina, int porPagina) throws SQLException {
        String patron = "%" + (buscar == null ? "" : buscar.trim()) + "%";
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        sql.append("WHERE (p.codigo_pago LIKE ? OR s.codigo_solicitud LIKE ? OR e.nombres LIKE ?) ");
        if (estado != null && !estado.isBlank()) sql.append("AND p.estado = ? ");
        sql.append("ORDER BY p.fecha_registro DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        List<Pago> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, patron); ps.setString(i++, patron); ps.setString(i++, patron);
            if (estado != null && !estado.isBlank()) ps.setString(i++, estado);
            ps.setInt(i++, Math.max(pagina - 1, 0) * porPagina);
            ps.setInt(i, porPagina);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public int contar(String buscar, String estado) throws SQLException {
        String patron = "%" + (buscar == null ? "" : buscar.trim()) + "%";
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM dbo.pago p " +
            "INNER JOIN dbo.solicitud_matricula s ON s.id_solicitud = p.id_solicitud " +
            "INNER JOIN dbo.estudiante e ON e.id_estudiante = s.id_estudiante " +
            "WHERE (p.codigo_pago LIKE ? OR s.codigo_solicitud LIKE ? OR e.nombres LIKE ?) ");
        if (estado != null && !estado.isBlank()) sql.append("AND p.estado = ? ");
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, patron); ps.setString(i++, patron); ps.setString(i++, patron);
            if (estado != null && !estado.isBlank()) ps.setString(i, estado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public Pago obtenerPorId(int idPago) throws SQLException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE p.id_pago = ?")) {
            ps.setInt(1, idPago);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Pago obtenerPorSolicitud(int idSolicitud) throws SQLException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE p.id_solicitud = ?")) {
            ps.setInt(1, idSolicitud);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Registra un pago nuevo. Devuelve el ID generado. */
    public int insertar(Pago pago) throws SQLException {
        String sql = "INSERT INTO dbo.pago " +
            "(codigo_pago,id_solicitud,concepto,monto,fecha_pago,medio_pago,codigo_operacion,comprobante_archivo,estado) " +
            "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pago.getCodigoPago());
            ps.setInt(2, pago.getIdSolicitud());
            ps.setString(3, pago.getConcepto());
            ps.setBigDecimal(4, pago.getMonto());
            ps.setDate(5, Date.valueOf(pago.getFechaPago()));
            ps.setString(6, pago.getMedioPago());
            ps.setString(7, pago.getCodigoOperacion());
            ps.setString(8, pago.getComprobanteArchivo());
            ps.setString(9, pago.getEstado() == null ? "En revisión" : pago.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Confirma o rechaza un pago (solo Tesorería). */
    public void validarPago(int idPago, String nuevoEstado, String observacion, int idUsuario) throws SQLException {
        String sql = "UPDATE dbo.pago SET estado=?, observacion=?, id_usuario_valido=?, fecha_validacion=SYSDATETIME() WHERE id_pago=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, observacion);
            ps.setInt(3, idUsuario);
            ps.setInt(4, idPago);
            ps.executeUpdate();
        }
    }

    /** Total de ingresos confirmados o pagados (excluyendo pendientes, rechazados y anulados). */
    public BigDecimal totalConfirmado() throws SQLException {
        String sql = "SELECT ISNULL(SUM(monto),0) FROM dbo.pago WHERE estado IN ('Pagado','Confirmado')";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    /** Total monetario pendiente de cobro o validación. */
    public BigDecimal totalPendiente() throws SQLException {
        String sql = "SELECT ISNULL(SUM(monto),0) FROM dbo.pago WHERE estado IN ('Pendiente','En revisión')";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public int contarTodos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.pago";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int contarConfirmados() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.pago WHERE estado IN ('Pagado','Confirmado')";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Inserta un pago completo vinculando solicitud y opcionalmente matrícula. */
    public int insertarPagoReal(Pago pago) throws SQLException {
        String sql = "INSERT INTO dbo.pago " +
            "(codigo_pago, id_solicitud, id_matricula, concepto, monto, fecha_pago, medio_pago, codigo_operacion, estado, id_usuario_valido, fecha_validacion, observacion) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CASE WHEN ? IN ('Pagado','Confirmado') THEN SYSDATETIME() ELSE NULL END, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pago.getCodigoPago());
            ps.setInt(2, pago.getIdSolicitud());
            if (pago.getIdMatricula() != null && pago.getIdMatricula() > 0) {
                ps.setInt(3, pago.getIdMatricula());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, pago.getConcepto());
            ps.setBigDecimal(5, pago.getMonto());
            ps.setDate(6, Date.valueOf(pago.getFechaPago()));
            ps.setString(7, pago.getMedioPago());
            ps.setString(8, pago.getCodigoOperacion());
            String est = (pago.getEstado() == null || pago.getEstado().isBlank()) ? "Pagado" : pago.getEstado();
            ps.setString(9, est);
            if (pago.getIdUsuarioValido() != null && pago.getIdUsuarioValido() > 0) {
                ps.setInt(10, pago.getIdUsuarioValido());
            } else {
                ps.setNull(10, Types.INTEGER);
            }
            ps.setString(11, est);
            ps.setString(12, pago.getObservacion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Obtiene el id_solicitud asociado a una matrícula existente. */
    public Integer obtenerIdSolicitudPorMatricula(int idMatricula) throws SQLException {
        String sql = "SELECT id_solicitud FROM dbo.matricula WHERE id_matricula = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMatricula);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public int contarPendientes() throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.pago WHERE estado IN ('Pendiente','En revisión')";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Genera el siguiente código de pago. */
    public String generarCodigoPago() throws SQLException {
        String sql = "SELECT TOP 1 codigo_pago FROM dbo.pago WHERE codigo_pago LIKE 'PAG-' + CAST(YEAR(GETDATE()) AS VARCHAR) + '-%' ORDER BY id_pago DESC";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int siguiente = 1;
            if (rs.next()) {
                String ultimo = rs.getString(1);
                String[] partes = ultimo.split("-");
                if (partes.length == 3) {
                    try { siguiente = Integer.parseInt(partes[2]) + 1; } catch (NumberFormatException ignored) {}
                }
            }
            return String.format("PAG-%d-%04d", java.time.Year.now().getValue(), siguiente);
        }
    }

    /** Lista todos los pagos asociados a un estudiante específico. */
    public List<Pago> listarPorEstudiante(int idEstudiante) throws SQLException {
        String sql = SELECT_BASE + "WHERE e.id_estudiante = ? ORDER BY p.fecha_pago DESC, p.id_pago DESC";
        List<Pago> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }
}
