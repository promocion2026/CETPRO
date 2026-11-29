package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.AuditoriaDAO;
import com.example.plantillaweb.dao.PagoDAO;
import com.example.plantillaweb.dao.SolicitudMatriculaDAO;
import com.example.plantillaweb.model.Pago;
import com.example.plantillaweb.model.SolicitudMatricula;
import com.example.plantillaweb.model.Usuario;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador del módulo "Control de Pagos" conectado 100% a SQL Server (dbo.pago).
 */
@WebServlet(name = "pagoServlet", value = { "/pagos", "/pago" })
public class PagoServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(PagoServlet.class.getName());
    private final PagoDAO pagoDAO = new PagoDAO();
    private final SolicitudMatriculaDAO solicitudDAO = new SolicitudMatriculaDAO();
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAO();

    public static class TransaccionVisual {
        private final int id;
        private final String codigoPago;
        private final String estudiante;
        private final String avatar;
        private final String concepto;
        private final String monto;
        private final String fecha;
        private final String metodo;
        private final String estado;
        private final String claseBadge;

        public TransaccionVisual(int id, String codigoPago, String estudiante, String avatar, String concepto,
                                 String monto, String fecha, String metodo, String estado, String claseBadge) {
            this.id = id;
            this.codigoPago = codigoPago;
            this.estudiante = estudiante;
            this.avatar = avatar;
            this.concepto = concepto;
            this.monto = monto;
            this.fecha = fecha;
            this.metodo = metodo;
            this.estado = estado;
            this.claseBadge = claseBadge;
        }

        public int getId() { return id; }
        public String getCodigoPago() { return codigoPago; }
        public String getEstudiante() { return estudiante; }
        public String getAvatar() { return avatar; }
        public String getConcepto() { return concepto; }
        public String getMonto() { return monto; }
        public String getFecha() { return fecha; }
        public String getMetodo() { return metodo; }
        public String getEstado() { return estado; }
        public String getClaseBadge() { return claseBadge; }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if ("exportar".equals(accion) || "csv".equals(accion)) {
            exportarCsv(response);
            return;
        }

        String buscar = request.getParameter("q");
        String estado = request.getParameter("estado");
        String rango = request.getParameter("rango");

        List<TransaccionVisual> todas = new ArrayList<>();
        BigDecimal totalRecaudado = BigDecimal.ZERO;
        BigDecimal totalPendiente = BigDecimal.ZERO;
        int totalRegistros = 0;
        int totalConfirmados = 0;
        int totalPendientesCnt = 0;

        try {
            List<Pago> dbPagos = pagoDAO.listar(buscar, estado, 1, 500);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (Pago p : dbPagos) {
                String fec = p.getFechaPago() != null ? p.getFechaPago().format(fmt) : "—";
                String mnt = p.getMonto() != null
                        ? "S/ " + String.format(Locale.US, "%,.2f", p.getMonto())
                        : "S/ 0.00";
                String est = p.getEstado() != null ? p.getEstado() : "Pendiente";
                String badgeClass = resolverClaseBadge(est);

                todas.add(new TransaccionVisual(
                        p.getIdPago(),
                        p.getCodigoPago() != null ? p.getCodigoPago() : ("PAG-" + p.getIdPago()),
                        p.getNombreEstudiante() != null ? p.getNombreEstudiante() : "Estudiante",
                        resolverAvatar(p.getNombreEstudiante()),
                        p.getConcepto() != null ? p.getConcepto() : "Concepto Institucional",
                        mnt,
                        fec,
                        p.getMedioPago() != null ? p.getMedioPago() : "Efectivo",
                        est,
                        badgeClass
                ));
            }

            totalRecaudado = pagoDAO.totalConfirmado();
            totalPendiente = pagoDAO.totalPendiente();
            totalRegistros = pagoDAO.contarTodos();
            totalConfirmados = pagoDAO.contarConfirmados();
            totalPendientesCnt = pagoDAO.contarPendientes();

            List<SolicitudMatricula> matriculasDisponibles = solicitudDAO.listarMatriculasCompletas();
            request.setAttribute("matriculasDisponibles", matriculasDisponibles);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error cargando pagos desde SQL Server", e);
            Flash.error(request, "No se pudieron cargar los pagos desde la base de datos.");
        }

        String promedioTxt = "Promedio S/ 0.00 c/u";
        if (totalConfirmados > 0) {
            BigDecimal prom = totalRecaudado.divide(BigDecimal.valueOf(totalConfirmados), 2, RoundingMode.HALF_UP);
            promedioTxt = "Promedio S/ " + String.format(Locale.US, "%,.2f", prom) + " c/u";
        }
        String tasaMorosidad = totalRegistros > 0
                ? Math.round((totalPendientesCnt * 100.0) / totalRegistros) + "%"
                : "0%";

        request.setAttribute("totalRecaudado", "S/ " + String.format(Locale.US, "%,.2f", totalRecaudado));
        request.setAttribute("subTotalRecaudado", totalConfirmados + " pagos confirmados");
        request.setAttribute("pagosPendientes", "S/ " + String.format(Locale.US, "%,.2f", totalPendiente));
        request.setAttribute("subPagosPendientes", totalPendientesCnt + " pagos por validar/cobrar");
        request.setAttribute("pagosDelMes", totalRegistros + " Transacciones");
        request.setAttribute("subPagosDelMes", promedioTxt);
        request.setAttribute("tasaMorosidad", tasaMorosidad);

        request.setAttribute("transacciones", todas);
        request.setAttribute("totalTransacciones", todas.size());
        request.setAttribute("q", buscar);
        request.setAttribute("estadoSeleccionado", estado);
        request.setAttribute("rangoSeleccionado", rango);

        request.getRequestDispatcher("/WEB-INF/views/pagos/lista.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        Usuario usuario = (Usuario) request.getSession().getAttribute("usuario");
        Integer idUsuario = usuario != null ? usuario.getIdUsuario() : null;

        try {
            if ("registrar".equals(accion)) {
                registrarPago(request, idUsuario);
            } else if ("cambiar_estado".equals(accion)) {
                cambiarEstadoPago(request, idUsuario);
            } else {
                Flash.error(request, "Acción de pago no reconocida.");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error procesando operación de pago", e);
            Flash.error(request, "Error de base de datos al procesar el pago.");
        }

        response.sendRedirect(request.getContextPath() + "/pagos");
    }

    private void registrarPago(HttpServletRequest request, Integer idUsuario) throws SQLException {
        int idMatricula = parseEntero(request.getParameter("idMatricula"), 0);
        String concepto = valor(request.getParameter("concepto"));
        String montoStr = valor(request.getParameter("monto"));
        String metodo = valor(request.getParameter("metodo"));
        String codigoOp = valor(request.getParameter("codigoOperacion"));
        String observacion = valor(request.getParameter("observacion"));

        if (idMatricula <= 0 || concepto.isEmpty() || montoStr.isEmpty() || metodo.isEmpty()) {
            Flash.error(request, "Matrícula, concepto, monto y medio de pago son obligatorios.");
            return;
        }

        BigDecimal monto;
        try {
            monto = new BigDecimal(montoStr.replace(",", "."));
        } catch (NumberFormatException e) {
            Flash.error(request, "El monto ingresado no es válido.");
            return;
        }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            Flash.error(request, "El monto del pago debe ser mayor a cero.");
            return;
        }

        Integer idSolicitud = pagoDAO.obtenerIdSolicitudPorMatricula(idMatricula);
        if (idSolicitud == null || idSolicitud <= 0) {
            Flash.error(request, "No se encontró la solicitud asociada a la matrícula seleccionada.");
            return;
        }

        Pago p = new Pago();
        p.setCodigoPago(pagoDAO.generarCodigoPago());
        p.setIdSolicitud(idSolicitud);
        p.setIdMatricula(idMatricula);
        p.setConcepto(concepto);
        p.setMonto(monto.setScale(2, RoundingMode.HALF_UP));
        p.setFechaPago(LocalDate.now());
        p.setMedioPago(metodo);
        p.setCodigoOperacion(codigoOp.isEmpty() ? null : codigoOp);
        p.setEstado("Pagado");
        p.setIdUsuarioValido(idUsuario);
        p.setObservacion(observacion.isEmpty() ? null : observacion);

        int idGenerado = pagoDAO.insertarPagoReal(p);
        if (idGenerado > 0) {
            auditoriaDAO.registrar("pago", "CREAR", idGenerado,
                    "Pago registrado " + p.getCodigoPago() + " por S/ " + p.getMonto() + " (" + concepto + ")",
                    idUsuario, request.getRemoteAddr());
            Flash.exito(request, "Pago " + p.getCodigoPago() + " registrado correctamente por S/ " + p.getMonto() + ".");
        } else {
            Flash.error(request, "No se pudo registrar el pago en la base de datos.");
        }
    }

    private void cambiarEstadoPago(HttpServletRequest request, Integer idUsuario) throws SQLException {
        int idPago = parseEntero(request.getParameter("idPago"), 0);
        String nuevoEstado = valor(request.getParameter("nuevoEstado"));
        String observacion = valor(request.getParameter("observacion"));

        List<String> validos = List.of("Pagado", "Confirmado", "Pendiente", "En revisión", "Anulado", "Rechazado");
        if (idPago <= 0 || !validos.contains(nuevoEstado)) {
            Flash.error(request, "Datos inválidos para actualizar el estado del pago.");
            return;
        }
        if (("Anulado".equals(nuevoEstado) || "Rechazado".equals(nuevoEstado)) && observacion.isEmpty()) {
            Flash.error(request, "Debe indicar un motivo u observación para anular o rechazar el pago.");
            return;
        }

        int usr = idUsuario != null ? idUsuario : 1;
        pagoDAO.validarPago(idPago, nuevoEstado, observacion.isEmpty() ? null : observacion, usr);
        auditoriaDAO.registrar("pago", "CAMBIAR_ESTADO", idPago,
                "Estado de pago actualizado a " + nuevoEstado + (observacion.isEmpty() ? "" : " - Motivo: " + observacion),
                idUsuario, request.getRemoteAddr());
        Flash.exito(request, "Estado del pago actualizado a: " + nuevoEstado);
    }

    private void exportarCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"reporte_pagos_cetpro_mercedes.csv\"");
        response.setCharacterEncoding("UTF-8");

        try (PrintWriter writer = response.getWriter()) {
            writer.println("\uFEFFCodigo,Estudiante,Concepto de Pago,Monto,Fecha,Metodo,Estado");
            List<Pago> lista = pagoDAO.listar(null, null, 1, 5000);
            for (Pago p : lista) {
                writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                        limpiarCsv(p.getCodigoPago()),
                        limpiarCsv(p.getNombreEstudiante()),
                        limpiarCsv(p.getConcepto()),
                        p.getMonto() != null ? p.getMonto().setScale(2, RoundingMode.HALF_UP).toPlainString() : "0.00",
                        p.getFechaPago() != null ? p.getFechaPago().toString() : "",
                        limpiarCsv(p.getMedioPago()),
                        limpiarCsv(p.getEstado()));
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error exportando CSV de pagos", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error exportando pagos");
        }
    }

    private static String limpiarCsv(String s) {
        return s == null ? "" : s.replace("\"", "\"\"");
    }

    private static String resolverClaseBadge(String est) {
        if ("Pendiente".equalsIgnoreCase(est) || "En revisión".equalsIgnoreCase(est)) {
            return "badge-pago-pendiente";
        }
        if ("Vencido".equalsIgnoreCase(est) || "Rechazado".equalsIgnoreCase(est) || "Anulado".equalsIgnoreCase(est)) {
            return "badge-pago-vencido";
        }
        return "badge-pago-pagado";
    }

    private String resolverAvatar(String nombre) {
        if (nombre == null) return "admin_avatar.svg";
        String n = nombre.toLowerCase();
        if (n.contains("sofia") || n.contains("sofía")) return "sofia.svg";
        if (n.contains("mateo")) return "mateo.svg";
        if (n.contains("valentina")) return "valentina.svg";
        if (n.contains("thiago")) return "thiago.svg";
        if (n.contains("camila")) return "camila.svg";
        if (n.contains("marcos")) return "marcos.svg";
        if (n.contains("elena")) return "elena.svg";
        return "admin_avatar.svg";
    }

    private static String valor(String s) {
        return s == null ? "" : s.trim();
    }

    private static int parseEntero(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }
}
