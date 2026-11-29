package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.AuditoriaDAO;
import com.example.plantillaweb.dao.PeriodoDAO;
import com.example.plantillaweb.model.PeriodoAcademico;
import com.example.plantillaweb.model.Usuario;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Administración de Períodos Académicos (dbo.periodo_academico).
 * Solo accesible para Administradores (protegido por AuthFilter).
 */
@WebServlet(name = "periodoServlet", value = { "/periodos", "/periodo" })
public class PeriodoServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(PeriodoServlet.class.getName());
    private final PeriodoDAO periodoDAO = new PeriodoDAO();
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String buscar = valor(request.getParameter("q"));
            String estadoFiltro = valor(request.getParameter("estado"));

            List<PeriodoAcademico> todos = periodoDAO.listarPeriodos();
            List<PeriodoAcademico> filtrados = new ArrayList<>();
            String qLower = buscar.toLowerCase();

            for (PeriodoAcademico p : todos) {
                boolean matchTexto = qLower.isEmpty()
                        || (p.getCodigo() != null && p.getCodigo().toLowerCase().contains(qLower))
                        || (p.getNombre() != null && p.getNombre().toLowerCase().contains(qLower));
                boolean matchEstado = estadoFiltro.isEmpty()
                        || ("activo".equalsIgnoreCase(estadoFiltro) && p.isEstado())
                        || ("cerrado".equalsIgnoreCase(estadoFiltro) && !p.isEstado());
                if (matchTexto && matchEstado) {
                    filtrados.add(p);
                }
            }

            request.setAttribute("periodos", filtrados);
            request.setAttribute("periodoVigente", periodoDAO.obtenerPeriodoActivo());
            request.setAttribute("buscar", buscar);
            request.setAttribute("estadoFiltro", estadoFiltro);
            request.getRequestDispatcher("/WEB-INF/views/periodos/lista.jsp").forward(request, response);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error cargando períodos académicos", e);
            Flash.error(request, "Error al consultar los períodos académicos.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = valor(request.getParameter("accion"));
        Usuario usuario = (Usuario) request.getSession().getAttribute("usuario");
        Integer idUsuario = usuario != null ? usuario.getIdUsuario() : null;

        try {
            if ("guardar".equals(accion)) {
                guardarPeriodo(request, idUsuario);
            } else if ("cambiar_estado".equals(accion)) {
                cambiarEstado(request, idUsuario);
            } else {
                Flash.error(request, "Acción no reconocida.");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error en operación de período académico", e);
            Flash.error(request, "Error de base de datos al procesar el período.");
        }
        response.sendRedirect(request.getContextPath() + "/periodos");
    }

    private void guardarPeriodo(HttpServletRequest request, Integer idUsuario) throws SQLException {
        int id = parseEntero(request.getParameter("idPeriodo"), 0);
        String codigo = valor(request.getParameter("codigo"));
        String nombre = valor(request.getParameter("nombre"));
        String anioStr = valor(request.getParameter("anioAcademico"));
        String fiStr = valor(request.getParameter("fechaInicio"));
        String ffStr = valor(request.getParameter("fechaFin"));
        boolean activo = "1".equals(request.getParameter("estado")) || "true".equalsIgnoreCase(request.getParameter("estado"));

        if (codigo.isEmpty() || nombre.isEmpty() || fiStr.isEmpty() || ffStr.isEmpty()) {
            Flash.error(request, "Código, nombre, fecha de inicio y fecha de fin son obligatorios.");
            return;
        }

        LocalDate fi;
        LocalDate ff;
        try {
            fi = LocalDate.parse(fiStr);
            ff = LocalDate.parse(ffStr);
        } catch (DateTimeParseException e) {
            Flash.error(request, "Formato de fecha inválido.");
            return;
        }

        if (!ff.isAfter(fi)) {
            Flash.error(request, "La fecha de fin debe ser posterior a la fecha de inicio.");
            return;
        }

        int anio = parseEntero(anioStr, fi.getYear());
        if (anio < 2000 || anio > 2100) {
            Flash.error(request, "El año académico debe estar entre 2000 y 2100.");
            return;
        }

        if (periodoDAO.existeCodigo(codigo, id)) {
            Flash.error(request, "Ya existe un período con el código: " + codigo);
            return;
        }

        PeriodoAcademico p = new PeriodoAcademico();
        p.setIdPeriodo(id);
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setAnioAcademico(anio);
        p.setFechaInicio(fi);
        p.setFechaFin(ff);
        p.setEstado(id == 0 ? true : activo);

        if (id == 0) {
            int nuevoId = periodoDAO.insertarPeriodo(p);
            auditoriaDAO.registrar("periodo_academico", "CREAR", nuevoId,
                    "Período creado: " + codigo + " (" + nombre + ")", idUsuario, request.getRemoteAddr());
            Flash.exito(request, "Período académico registrado correctamente.");
        } else {
            boolean ok = periodoDAO.actualizarPeriodo(p);
            if (ok) {
                auditoriaDAO.registrar("periodo_academico", "ACTUALIZAR", id,
                        "Período actualizado: " + codigo + " (" + nombre + ")", idUsuario, request.getRemoteAddr());
                Flash.exito(request, "Período académico actualizado correctamente.");
            } else {
                Flash.error(request, "No se encontró el período a actualizar.");
            }
        }
    }

    private void cambiarEstado(HttpServletRequest request, Integer idUsuario) throws SQLException {
        int id = parseEntero(request.getParameter("idPeriodo"), 0);
        boolean activo = "1".equals(request.getParameter("nuevoEstado")) || "true".equalsIgnoreCase(request.getParameter("nuevoEstado"));
        if (id <= 0) {
            Flash.error(request, "ID de período inválido.");
            return;
        }
        if (periodoDAO.cambiarEstadoPeriodo(id, activo)) {
            auditoriaDAO.registrar("periodo_academico", "CAMBIAR_ESTADO", id,
                    "Estado cambiado a " + (activo ? "Activo" : "Cerrado"), idUsuario, request.getRemoteAddr());
            Flash.exito(request, "Período " + (activo ? "activado" : "cerrado") + " correctamente.");
        } else {
            Flash.error(request, "No se encontró el período.");
        }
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
