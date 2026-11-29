package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.AuditoriaDAO;
import com.example.plantillaweb.dao.DocenteDAO;
import com.example.plantillaweb.model.Docente;
import com.example.plantillaweb.model.Usuario;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * CRUD de docentes. Mismo patrón que PersonaServlet: GET solo muestra, POST
 * solo modifica,
 * crear/editar ocurre en un modal dentro de lista.jsp.
 */
@WebServlet(name = "docenteServlet", value = "/docentes")
public class DocenteServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(DocenteServlet.class.getName());
    private static final int POR_PAGINA = 5000;

    private final DocenteDAO docenteDAO = new DocenteDAO();
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            mostrarLista(request, response, new Docente(), false);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error consultando docentes", e);
            Flash.error(request, "No se pudo cargar la información de docentes.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("guardar".equals(accion)) {
                guardar(request, response);
            } else if ("eliminar".equals(accion)) {
                eliminar(request, response);
            } else if ("cambiar_estado".equals(accion)) {
                cambiarEstado(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/docentes");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error guardando el docente", e);
            Flash.error(request, "Ocurrió un error al guardar los datos.");
            response.sendRedirect(request.getContextPath() + "/docentes");
        }
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response, Docente docente,
            boolean abrirModal) throws SQLException, ServletException, IOException {
        String buscar = request.getParameter("buscar");
        int pagina = Math.max(parseEntero(request.getParameter("pagina"), 1), 1);

        int total = docenteDAO.contar(buscar);
        int totalPaginas = Math.max((int) Math.ceil(total / (double) POR_PAGINA), 1);
        pagina = Math.min(pagina, totalPaginas);

        request.setAttribute("docentes", docenteDAO.listar(buscar, pagina, POR_PAGINA));
        request.setAttribute("buscar", buscar == null ? "" : buscar);
        request.setAttribute("pagina", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.setAttribute("docente", docente);
        request.setAttribute("abrirModal", abrirModal);
        request.getRequestDispatcher("/WEB-INF/views/docente/lista.jsp").forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = parseEntero(request.getParameter("idDocente"), 0);

        Docente d = new Docente();
        d.setIdDocente(id);
        d.setNombre(valor(request.getParameter("nombre")));
        d.setApellido(valor(request.getParameter("apellido")));
        d.setDni(valor(request.getParameter("dni")));
        d.setEspecialidad(valor(request.getParameter("especialidad")));
        d.setTelefono(valor(request.getParameter("telefono")));

        String error = validar(d);
        if (error != null) {
            Flash.error(request, error);
            mostrarLista(request, response, d, true);
            return;
        }

        if (id == 0) {
            docenteDAO.insertar(d);
            Flash.exito(request, "Docente creado correctamente.");
        } else {
            docenteDAO.actualizar(d);
            Flash.exito(request, "Docente actualizado correctamente.");
        }
        response.sendRedirect(request.getContextPath() + "/docentes");
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = parseEntero(request.getParameter("id"), 0);
        docenteDAO.eliminar(id);
        Usuario u = (Usuario) request.getSession().getAttribute("usuario");
        auditoriaDAO.registrar("docente", "DESACTIVAR", id, "Docente desactivado",
                u != null ? u.getIdUsuario() : null, request.getRemoteAddr());
        Flash.exito(request, "Docente desactivado correctamente.");
        response.sendRedirect(request.getContextPath() + "/docentes");
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = parseEntero(request.getParameter("id"), 0);
        boolean activo = "1".equals(request.getParameter("nuevoEstado"))
                || "true".equalsIgnoreCase(request.getParameter("nuevoEstado"));
        docenteDAO.cambiarEstado(id, activo);
        Usuario u = (Usuario) request.getSession().getAttribute("usuario");
        auditoriaDAO.registrar("docente", activo ? "ACTIVAR" : "DESACTIVAR", id,
                "Docente " + (activo ? "activado" : "desactivado"),
                u != null ? u.getIdUsuario() : null, request.getRemoteAddr());
        Flash.exito(request, "Docente " + (activo ? "activado" : "desactivado") + " correctamente.");
        response.sendRedirect(request.getContextPath() + "/docentes");
    }

    private String validar(Docente d) throws SQLException {
        if (d.getNombre().isBlank() || d.getApellido().isBlank() || d.getDni().isBlank()
                || d.getEspecialidad().isBlank() || d.getTelefono().isBlank()) {
            return "Todos los campos son obligatorios.";
        }
        if (!d.getDni().matches("\\d{8}")) {
            return "El DNI debe tener exactamente 8 dígitos.";
        }
        if (docenteDAO.existeDni(d.getDni(), d.getIdDocente())) {
            return "Ya existe otro docente con ese DNI.";
        }
        return null;
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private int parseEntero(String texto, int porDefecto) {
        try {
            return texto == null ? porDefecto : Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
