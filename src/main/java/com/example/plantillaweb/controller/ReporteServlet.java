package com.example.plantillaweb.controller;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.dao.PeriodoDAO;
import com.example.plantillaweb.model.PeriodoAcademico;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador de la sección "Reportes y Estadísticas" conectado 100% a SQL Server.
 */
@WebServlet(name = "reporteServlet", value = { "/reportes", "/reporte" })
public class ReporteServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ReporteServlet.class.getName());
    private final PeriodoDAO periodoDAO = new PeriodoDAO();

    public static class BarraPrograma {
        private final String etiqueta;
        private final int valor;
        private final int porcentajeAltura;

        public BarraPrograma(String etiqueta, int valor, int porcentajeAltura) {
            this.etiqueta = etiqueta;
            this.valor = valor;
            this.porcentajeAltura = porcentajeAltura;
        }

        public String getEtiqueta() { return etiqueta; }
        public int getValor() { return valor; }
        public int getPorcentajeAltura() { return porcentajeAltura; }
    }

    public static class ResumenPrograma {
        private final String programa;
        private final int matriculados;
        private final int activos;
        private final int graduados;
        private final String tasaRetencion;

        public ResumenPrograma(String programa, int matriculados, int activos, int graduados, String tasaRetencion) {
            this.programa = programa;
            this.matriculados = matriculados;
            this.activos = activos;
            this.graduados = graduados;
            this.tasaRetencion = tasaRetencion;
        }

        public String getPrograma() { return programa; }
        public int getMatriculados() { return matriculados; }
        public int getActivos() { return activos; }
        public int getGraduados() { return graduados; }
        public String getTasaRetencion() { return tasaRetencion; }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        Integer anio = parseEnteroObj(request.getParameter("anio"));
        Integer idPeriodo = parseEnteroObj(request.getParameter("idPeriodo"));

        List<BarraPrograma> barras = new ArrayList<>();
        List<ResumenPrograma> resumenes = new ArrayList<>();
        List<Integer> aniosDisponibles = new ArrayList<>();
        List<PeriodoAcademico> periodosDisponibles = new ArrayList<>();

        int totalEst = 0;
        int estActivos = 0;
        int estInactivos = 0;
        int totalMatriculas = 0;
        int primerasMatriculas = 0;
        int ratificaciones = 0;
        BigDecimal totalIngresos = BigDecimal.ZERO;

        try (Connection con = Conexion.getConnection()) {
            aniosDisponibles = periodoDAO.listarAniosAcademicos();
            periodosDisponibles = periodoDAO.listarPeriodos();

            // 1. Matrículas por programa (reales, filtradas por año y/o período si se especifica)
            StringBuilder sqlProg = new StringBuilder(
                "SELECT p.nombre, " +
                "       COUNT(m.id_matricula) AS total_mats, " +
                "       SUM(CASE WHEN m.estado IN ('Activa','Matriculada') THEN 1 ELSE 0 END) AS activas, " +
                "       SUM(CASE WHEN m.estado = 'Completada' THEN 1 ELSE 0 END) AS completadas " +
                "FROM dbo.programa p " +
                "LEFT JOIN dbo.matricula m ON m.id_programa = p.id_programa " +
                "LEFT JOIN dbo.periodo_academico per ON per.id_periodo = m.id_periodo " +
                "WHERE 1=1 ");
            if (anio != null && anio > 0) {
                sqlProg.append("AND (m.id_matricula IS NULL OR ISNULL(per.anio_academico, YEAR(per.fecha_inicio)) = ?) ");
            }
            if (idPeriodo != null && idPeriodo > 0) {
                sqlProg.append("AND (m.id_matricula IS NULL OR m.id_periodo = ?) ");
            }
            sqlProg.append("GROUP BY p.id_programa, p.nombre ORDER BY total_mats DESC, p.nombre ASC");

            List<String> nombresProg = new ArrayList<>();
            List<Integer> totalesProg = new ArrayList<>();
            int maxMats = 1;

            try (PreparedStatement ps = con.prepareStatement(sqlProg.toString())) {
                int idx = 1;
                if (anio != null && anio > 0) ps.setInt(idx++, anio);
                if (idPeriodo != null && idPeriodo > 0) ps.setInt(idx, idPeriodo);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String nom = rs.getString("nombre");
                        int tot = rs.getInt("total_mats");
                        int act = rs.getInt("activas");
                        int comp = rs.getInt("completadas");
                        if (tot > maxMats) maxMats = tot;

                        String tasa = tot > 0 ? Math.round(((act + comp) * 100.0) / tot) + "%" : "0%";
                        resumenes.add(new ResumenPrograma(nom, tot, act, comp, tasa));
                        nombresProg.add(nom);
                        totalesProg.add(tot);
                    }
                }
            }

            for (int i = 0; i < nombresProg.size(); i++) {
                int val = totalesProg.get(i);
                int pct = val > 0 ? Math.max(8, (int) Math.round((val * 100.0) / maxMats)) : 0;
                String tag = nombresProg.get(i).replace("Téc. ", "");
                if (tag.length() > 10) tag = tag.substring(0, 10);
                barras.add(new BarraPrograma(tag, val, pct));
            }

            // 2. Exportación CSV real si se solicitó
            if ("exportar".equalsIgnoreCase(accion) || "csv".equalsIgnoreCase(accion)) {
                exportarCsv(response, resumenes);
                return;
            }

            // 3. Distribución real de estudiantes en dbo.estudiante
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) AS tot, SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END) AS act FROM dbo.estudiante");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalEst = rs.getInt("tot");
                    estActivos = rs.getInt("act");
                    estInactivos = Math.max(0, totalEst - estActivos);
                }
            }

            // 4. Totales reales de matrículas (primera vs ratificación)
            StringBuilder sqlMat = new StringBuilder(
                "SELECT COUNT(m.id_matricula) AS tot, " +
                "       SUM(CASE WHEN UPPER(m.tipo_matricula) = 'PRIMERA' THEN 1 ELSE 0 END) AS primeras, " +
                "       SUM(CASE WHEN UPPER(m.tipo_matricula) = 'RATIFICACION' THEN 1 ELSE 0 END) AS ratif " +
                "FROM dbo.matricula m " +
                "LEFT JOIN dbo.periodo_academico per ON per.id_periodo = m.id_periodo WHERE 1=1 ");
            if (anio != null && anio > 0) sqlMat.append("AND ISNULL(per.anio_academico, YEAR(per.fecha_inicio)) = ? ");
            if (idPeriodo != null && idPeriodo > 0) sqlMat.append("AND m.id_periodo = ? ");

            try (PreparedStatement ps = con.prepareStatement(sqlMat.toString())) {
                int idx = 1;
                if (anio != null && anio > 0) ps.setInt(idx++, anio);
                if (idPeriodo != null && idPeriodo > 0) ps.setInt(idx, idPeriodo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalMatriculas = rs.getInt("tot");
                        primerasMatriculas = rs.getInt("primeras");
                        ratificaciones = rs.getInt("ratif");
                    }
                }
            }

            // 5. Ingresos reales desde dbo.pago (Pagado / Confirmado)
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT ISNULL(SUM(monto), 0) FROM dbo.pago WHERE estado IN ('Pagado','Confirmado')");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totalIngresos = rs.getBigDecimal(1);
                }
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error cargando reportes desde SQL Server", e);
        }

        int pctActivos = totalEst > 0 ? (int) Math.round((estActivos * 100.0) / totalEst) : 0;
        int pctInactivos = totalEst > 0 ? (100 - pctActivos) : 0;

        request.setAttribute("aniosDisponibles", aniosDisponibles);
        request.setAttribute("periodosDisponibles", periodosDisponibles);
        request.setAttribute("anioAcademico", anio != null && anio > 0 ? String.valueOf(anio) : "Todos");
        request.setAttribute("idPeriodoSeleccionado", idPeriodo != null ? idPeriodo : 0);

        request.setAttribute("totalEstudiantesEstado", String.valueOf(totalEst));
        request.setAttribute("estActivosCount", estActivos);
        request.setAttribute("estInactivosCount", estInactivos);
        request.setAttribute("porcentajeActivo", pctActivos);
        request.setAttribute("porcentajeInactivo", pctInactivos);
        request.setAttribute("porcentajeGraduado", 0);

        request.setAttribute("totalMatriculasReporte", totalMatriculas);
        request.setAttribute("primerasMatriculasReporte", primerasMatriculas);
        request.setAttribute("ratificacionesReporte", ratificaciones);
        request.setAttribute("totalIngresosReporte", "S/ " + String.format("%,.2f", totalIngresos));

        request.setAttribute("barras", barras);
        request.setAttribute("resumenes", resumenes);

        request.getRequestDispatcher("/WEB-INF/views/reportes/lista.jsp").forward(request, response);
    }

    private void exportarCsv(HttpServletResponse response, List<ResumenPrograma> resumenes) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"reporte_academico_cetpro_mercedes.csv\"");
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter writer = response.getWriter()) {
            writer.println("\uFEFFPrograma,Matriculados,Activos,Completados,Tasa Vigencia");
            for (ResumenPrograma r : resumenes) {
                writer.printf("\"%s\",%d,%d,%d,\"%s\"%n",
                        r.getPrograma().replace("\"", "\"\""),
                        r.getMatriculados(), r.getActivos(), r.getGraduados(), r.getTasaRetencion());
            }
        }
    }

    private static Integer parseEnteroObj(String s) {
        try {
            return (s != null && !s.isBlank()) ? Integer.parseInt(s.trim()) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
