package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.ProgramaDAO;
import com.example.plantillaweb.model.Programa;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Administración de Programas Académicos (históricos, en configuración y disponibles).
 * GET  /programas                    → listado con filtro por estado y conteos de oferta/matrículas
 * POST /programas accion=guardar     → crear o editar programa validando todos los datos oficiales
 * POST /programas accion=cambiar_estado → cambiar estado sin eliminar registros ni romper FKs
 */
@WebServlet(name = "programaServlet", value = {"/programas", "/programa"})
public class ProgramaServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ProgramaServlet.class.getName());

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            Programa.ESTADO_DISPONIBLE,
            Programa.ESTADO_SIN_VACANTES,
            Programa.ESTADO_EN_CONFIGURACION,
            Programa.ESTADO_HISTORICO,
            Programa.ESTADO_INACTIVO
    );

    private final ProgramaDAO programaDAO = new ProgramaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filtroEstado = valor(request.getParameter("estado"), "");
        String filtroBuscar = valor(request.getParameter("q"), "");

        try {
            List<Programa> todos = programaDAO.listarTodos();

            long totalDisponibles     = todos.stream().filter(p -> p.isDisponible() || p.isSinVacantes()).count();
            long totalConfiguracion   = todos.stream().filter(Programa::isEnConfiguracion).count();
            long totalHistoricos      = todos.stream().filter(Programa::isHistorico).count();
            long totalInactivos       = todos.stream().filter(Programa::isInactivo).count();

            List<Programa> filtrados = todos;
            if (!filtroEstado.isEmpty()) {
                filtrados = filtrados.stream()
                        .filter(p -> filtroEstado.equalsIgnoreCase(p.getEstado()))
                        .toList();
            }
            if (!filtroBuscar.isEmpty()) {
                String q = filtroBuscar.toLowerCase();
                filtrados = filtrados.stream()
                        .filter(p -> (p.getNombre() != null && p.getNombre().toLowerCase().contains(q))
                                  || (p.getCodigo() != null && p.getCodigo().toLowerCase().contains(q)))
                        .toList();
            }

            request.setAttribute("programas", filtrados);
            request.setAttribute("filtroEstado", filtroEstado);
            request.setAttribute("buscar", filtroBuscar);
            request.setAttribute("totalProgramas", todos.size());
            request.setAttribute("totalDisponibles", totalDisponibles);
            request.setAttribute("totalConfiguracion", totalConfiguracion);
            request.setAttribute("totalHistoricos", totalHistoricos);
            request.setAttribute("totalInactivos", totalInactivos);

            request.getRequestDispatcher("/WEB-INF/views/programas/lista.jsp").forward(request, response);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error consultando programas", e);
            Flash.error(request, "No se pudo cargar el listado de programas.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = valor(request.getParameter("accion"), "");

        try {
            if ("guardar".equals(accion)) {
                guardar(request, response);
            } else if ("cambiar_estado".equals(accion)) {
                cambiarEstado(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/programas");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error procesando programa", e);
            Flash.error(request, "Ocurrió un error al procesar el programa académico.");
            response.sendRedirect(request.getContextPath() + "/programas");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int id = parseEntero(request.getParameter("idPrograma"), 0);
        boolean esNuevo = (id == 0);

        String codigo         = valor(request.getParameter("codigo"), "").toUpperCase().replaceAll("\\s+", "-");
        String nombre         = valor(request.getParameter("nombre"), "");
        String descripcion    = valor(request.getParameter("descripcion"), "");
        String duracionTexto  = valor(request.getParameter("duracionTexto"), "");
        String requisitos     = valor(request.getParameter("requisitos"), "");
        String imagen         = valor(request.getParameter("imagen"), "");
        String estado         = valor(request.getParameter("estado"), Programa.ESTADO_EN_CONFIGURACION);
        int duracionHoras     = parseEntero(request.getParameter("duracionHoras"), -1);
        BigDecimal costo      = parseDecimal(request.getParameter("costoMatricula"));

        // Validar todos los campos obligatorios reales (no inventar defaults ocultos)
        if (codigo.isEmpty() || codigo.length() > 20) {
            Flash.error(request, "Debe ingresar un código institucional válido (máximo 20 caracteres).");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (nombre.isEmpty() || nombre.length() > 150) {
            Flash.error(request, "Debe ingresar el nombre oficial del programa.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (descripcion.isEmpty()) {
            Flash.error(request, "Debe ingresar la descripción oficial del programa.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (duracionHoras <= 0) {
            Flash.error(request, "Debe ingresar la duración en horas mayor a 0.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (duracionTexto.isEmpty() || duracionTexto.length() > 100) {
            Flash.error(request, "Debe ingresar el texto oficial de duración.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (requisitos.isEmpty()) {
            Flash.error(request, "Debe ingresar los requisitos oficiales del programa.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (costo == null || costo.compareTo(BigDecimal.ZERO) < 0) {
            Flash.error(request, "Debe ingresar un costo de matrícula válido.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (!ESTADOS_VALIDOS.contains(estado)) {
            Flash.error(request, "El estado seleccionado no es válido.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }

        if (programaDAO.existeCodigo(codigo, id)) {
            Flash.error(request, "Ya existe un programa registrado con el código \"" + codigo + "\".");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }
        if (programaDAO.existeNombre(nombre, id)) {
            Flash.error(request, "Ya existe un programa registrado con el nombre \"" + nombre + "\".");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }

        Programa p = esNuevo ? new Programa() : programaDAO.obtenerPorId(id);
        if (p == null) {
            Flash.error(request, "No se encontró el programa a editar.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }

        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setDuracionHoras(duracionHoras);
        p.setDuracionTexto(duracionTexto);
        p.setRequisitos(requisitos);
        p.setCostoMatricula(costo);
        p.setImagen(imagen.isEmpty() ? null : imagen);
        p.setEstado(estado);

        if (esNuevo) {
            int nuevoId = programaDAO.insertar(p);
            if (nuevoId > 0) {
                Flash.exito(request, "Programa registrado correctamente en estado \"" + estado + "\": " + nombre);
            } else {
                Flash.error(request, "No se pudo registrar el programa.");
            }
        } else {
            programaDAO.actualizar(p);
            if (Programa.ESTADO_DISPONIBLE.equals(estado) && !p.isTieneOfertaCompleta()) {
                Flash.advertencia(request, "Programa actualizado. Aún no aparecerá en Matrícula hasta tener al menos 1 curso activo y 1 turno activo.");
            } else {
                Flash.exito(request, "Programa actualizado correctamente: " + nombre);
            }
        }
        response.sendRedirect(request.getContextPath() + "/programas");
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = parseEntero(request.getParameter("idPrograma"), 0);
        String nuevoEstado = valor(request.getParameter("nuevoEstado"), "");

        if (id <= 0 || !ESTADOS_VALIDOS.contains(nuevoEstado)) {
            Flash.error(request, "Datos inválidos para cambiar el estado del programa.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }

        Programa p = programaDAO.obtenerPorId(id);
        if (p == null) {
            Flash.error(request, "El programa no existe.");
            response.sendRedirect(request.getContextPath() + "/programas");
            return;
        }

        programaDAO.cambiarEstado(id, nuevoEstado);
        if (Programa.ESTADO_DISPONIBLE.equals(nuevoEstado) && !p.isTieneOfertaCompleta()) {
            Flash.advertencia(request, "Estado cambiado a \"disponible\". No aparecerá en Matrícula mientras no tenga cursos y turnos activos.");
        } else {
            Flash.exito(request, "Estado del programa \"" + p.getNombre() + "\" actualizado a \"" + nuevoEstado + "\".");
        }
        response.sendRedirect(request.getContextPath() + "/programas");
    }

    private static int parseEntero(String s, int def) {
        try { return (s != null && !s.isBlank()) ? Integer.parseInt(s.trim()) : def; }
        catch (NumberFormatException e) { return def; }
    }

    private static BigDecimal parseDecimal(String s) {
        try { return (s != null && !s.isBlank()) ? new BigDecimal(s.trim()) : null; }
        catch (NumberFormatException e) { return null; }
    }

    private static String valor(String s, String def) {
        return (s != null && !s.isBlank()) ? s.trim() : def;
    }
}
