package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.DocumentoDAO;
import com.example.plantillaweb.dao.EstudianteDAO;
import com.example.plantillaweb.dao.PagoDAO;
import com.example.plantillaweb.dao.PersonaDAO;
import com.example.plantillaweb.dao.ProgramaDAO;
import com.example.plantillaweb.dao.SolicitudMatriculaDAO;
import com.example.plantillaweb.model.Estudiante;
import com.example.plantillaweb.model.Persona;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador de la sección "Estudiantes" (Directorio institucional y gestión
 * de alumnos).
 */
@WebServlet(name = "personaServlet", value = { "/personas", "/estudiantes" })
public class PersonaServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(PersonaServlet.class.getName());
    private static final int POR_PAGINA = 5000;

    private final PersonaDAO personaDAO = new PersonaDAO();
    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final ProgramaDAO programaDAO = new ProgramaDAO();
    private final SolicitudMatriculaDAO solicitudDAO = new SolicitudMatriculaDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final DocumentoDAO documentoDAO = new DocumentoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("expediente".equalsIgnoreCase(accion)) {
                mostrarExpediente(request, response);
                return;
            }
            mostrarLista(request, response, new Persona(), false);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error consultando estudiantes y personas", e);
            Flash.error(request, "No se pudo cargar la información de estudiantes.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    private void mostrarExpediente(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int idEst = parseEntero(request.getParameter("id"), 0);
        if (idEst <= 0) {
            Flash.error(request, "Debe indicar un estudiante válido.");
            response.sendRedirect(request.getContextPath() + "/personas");
            return;
        }
        Estudiante est = estudianteDAO.buscarPorId(idEst);
        if (est == null) {
            Flash.error(request, "No se encontró el estudiante solicitado.");
            response.sendRedirect(request.getContextPath() + "/personas");
            return;
        }
        request.setAttribute("estudiante", est);
        request.setAttribute("matriculas", solicitudDAO.obtenerHistorialPorEstudiante(idEst));
        request.setAttribute("pagos", pagoDAO.listarPorEstudiante(idEst));
        request.setAttribute("documentos", documentoDAO.listarPorEstudiante(idEst));
        request.getRequestDispatcher("/WEB-INF/views/personas/expediente.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("guardar_estudiante".equals(accion)
                    || ("guardar".equals(accion) && request.getParameter("idEstudiante") != null)) {
                guardarEstudiante(request, response);
            } else if ("guardar".equals(accion)) {
                guardarPersona(request, response);
            } else if ("eliminar".equals(accion)) {
                eliminar(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/personas");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error guardando la información", e);
            Flash.error(request, "Ocurrió un error al guardar los datos.");
            response.sendRedirect(request.getContextPath() + "/personas");
        }
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response, Persona persona,
            boolean abrirModal) throws SQLException, ServletException, IOException {
        String buscar = request.getParameter("buscar");
        if (buscar == null)
            buscar = request.getParameter("q");

        // 1. Cargar estudiantes oficiales desde dbo.estudiante
        List<Estudiante> estudiantes;
        if (buscar != null && !buscar.isBlank()) {
            estudiantes = estudianteDAO.buscarPorTermino(buscar.trim());
        } else {
            estudiantes = estudianteDAO.listarTodos();
        }

        // 2. Cargar personas para compatibilidad
        int total = personaDAO.contar(buscar);
        int totalPaginas = Math.max((int) Math.ceil(total / (double) POR_PAGINA), 1);
        int pagina = Math.max(parseEntero(request.getParameter("pagina"), 1), 1);
        pagina = Math.min(pagina, totalPaginas);
        List<Persona> personas = personaDAO.listar(buscar, pagina, POR_PAGINA);

        request.setAttribute("estudiantes", estudiantes);
        request.setAttribute("totalEstudiantes", estudiantes.size());
        request.setAttribute("listaProgramas", programaDAO.listarActivos());
        request.setAttribute("personas", personas);
        request.setAttribute("buscar", buscar == null ? "" : buscar);
        request.setAttribute("pagina", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.setAttribute("persona", persona);
        request.setAttribute("abrirModal", abrirModal);

        request.getRequestDispatcher("/WEB-INF/views/personas/lista.jsp").forward(request, response);
    }

    private void guardarEstudiante(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int idEst = parseEntero(request.getParameter("idEstudiante"), 0);
        if (idEst <= 0) {
            Flash.error(request, "ID de estudiante no válido.");
            response.sendRedirect(request.getContextPath() + "/personas");
            return;
        }

        Estudiante e = estudianteDAO.buscarPorId(idEst);
        if (e == null) {
            Flash.error(request, "Estudiante no encontrado en la base de datos.");
            response.sendRedirect(request.getContextPath() + "/personas");
            return;
        }

        String nombres = valor(request.getParameter("nombres"));
        String paterno = valor(request.getParameter("apellidoPaterno"));
        String materno = valor(request.getParameter("apellidoMaterno"));
        String dni = valor(request.getParameter("numeroDocumento"));
        String tel = valor(request.getParameter("telefono"));
        String email = valor(request.getParameter("email"));
        String estadoStr = request.getParameter("estado");
        boolean estado = "Activo".equalsIgnoreCase(estadoStr) || "1".equals(estadoStr)
                || "true".equalsIgnoreCase(estadoStr);

        if (!nombres.isBlank())
            e.setNombres(nombres);
        if (!paterno.isBlank())
            e.setApellidoPaterno(paterno);
        if (!materno.isBlank())
            e.setApellidoMaterno(materno);
        if (!dni.isBlank())
            e.setNumeroDocumento(dni);
        e.setTelefono(tel);
        e.setEmail(email);
        e.setEstado(estado);

        estudianteDAO.actualizar(e);

        // Actualizar también en dbo.persona
        try {
            Persona p = new Persona();
            p.setNombre(e.getNombres());
            p.setApellido((e.getApellidoPaterno() + " " + e.getApellidoMaterno()).trim());
            p.setDni(e.getNumeroDocumento());
            p.setTelefono(e.getTelefono());
            p.setEstado(e.isEstado());
            personaDAO.insertar(p);
        } catch (Exception ignored) {
        }

        Flash.exito(request, "¡Estudiante " + e.getNombreCompleto() + " actualizado correctamente!");
        response.sendRedirect(request.getContextPath() + "/personas");
    }

    private void guardarPersona(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = parseEntero(request.getParameter("idPersona"), 0);

        Persona p = new Persona();
        p.setIdPersona(id);
        p.setNombre(valor(request.getParameter("nombre")));
        p.setApellido(valor(request.getParameter("apellido")));
        p.setDni(valor(request.getParameter("dni")));
        p.setTelefono(valor(request.getParameter("telefono")));

        String error = validar(p);
        if (error != null) {
            Flash.error(request, error);
            mostrarLista(request, response, p, true);
            return;
        }

        if (id == 0) {
            personaDAO.insertar(p);
            Flash.exito(request, "Persona creada correctamente.");
        } else {
            personaDAO.actualizar(p);
            Flash.exito(request, "Persona actualizada correctamente.");
        }
        response.sendRedirect(request.getContextPath() + "/personas");
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = parseEntero(request.getParameter("id"), 0);
        int idEst = parseEntero(request.getParameter("idEstudiante"), 0);

        if (idEst > 0) {
            Estudiante e = estudianteDAO.buscarPorId(idEst);
            if (e != null) {
                e.setEstado(false);
                estudianteDAO.actualizar(e);
                Flash.exito(request, "Estudiante dado de baja correctamente.");
            }
        } else if (id > 0) {
            personaDAO.eliminar(id);
            Flash.exito(request, "Persona eliminada correctamente.");
        }
        response.sendRedirect(request.getContextPath() + "/personas");
    }

    private String validar(Persona p) throws SQLException {
        if (p.getNombre().isBlank() || p.getApellido().isBlank() || p.getDni().isBlank()
                || p.getTelefono().isBlank()) {
            return "Todos los campos son obligatorios.";
        }
        if (!p.getDni().matches("\\d{8}")) {
            return "El DNI debe tener exactamente 8 dígitos.";
        }
        if (personaDAO.existeDni(p.getDni(), p.getIdPersona())) {
            return "Ya existe otra persona con ese DNI.";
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
