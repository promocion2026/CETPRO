package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.CursoDAO;
import com.example.plantillaweb.dao.ModuloFormativoDAO;
import com.example.plantillaweb.dao.ProgramaDAO;
import com.example.plantillaweb.model.Curso;
import com.example.plantillaweb.model.ModuloFormativo;
import com.example.plantillaweb.model.Programa;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * CRUD de Cursos organizado por Programa y Ciclo.
 * GET  /cursos                → lista con filtros por programa y ciclo
 * GET  /cursos?accion=cursos_por_programa&idPrograma=X&ciclo=Y → AJAX JSON
 * POST /cursos  accion=guardar   → crear o editar curso
 * POST /cursos  accion=eliminar  → borrado lógico (solo sin matrículas)
 */
@WebServlet(name = "cursoServlet", value = {"/cursos", "/curso"})
public class CursoServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(CursoServlet.class.getName());

    private static final int POR_PAGINA = 5000; // DataTables cliente

    private final CursoDAO cursoDAO = new CursoDAO();
    private final ProgramaDAO programaDAO = new ProgramaDAO();
    private final ModuloFormativoDAO moduloDAO = new ModuloFormativoDAO();

    // ── GET ─────────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        // AJAX: cursos filtrados por programa y ciclo para selectores en matrícula
        if ("cursos_por_programa".equalsIgnoreCase(accion)) {
            responderCursosPorProgramaJson(request, response);
            return;
        }

        try {
            cargarListaConFiltros(request, response);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error consultando cursos", e);
            Flash.error(request, "No se pudo cargar el listado de cursos.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    private void cargarListaConFiltros(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String filtroPrograma = request.getParameter("idPrograma");
        String filtroCiclo    = request.getParameter("ciclo");
        String filtroBuscar   = request.getParameter("q");

        List<Programa> programas = programaDAO.listarConfigurables();

        Integer idPrograma = null;
        try {
            if (filtroPrograma != null && !filtroPrograma.isBlank())
                idPrograma = Integer.parseInt(filtroPrograma.trim());
        } catch (NumberFormatException ignored) {}

        // Si no se eligió programa, usar el primero disponible
        if (idPrograma == null && !programas.isEmpty())
            idPrograma = programas.get(0).getIdPrograma();

        List<Curso> cursos = (idPrograma != null)
                ? cursoDAO.listarPorProgramaYCiclo(idPrograma, filtroCiclo)
                : cursoDAO.listarTodos();

        // Búsqueda en memoria por nombre/código
        if (filtroBuscar != null && !filtroBuscar.isBlank()) {
            String q = filtroBuscar.trim().toLowerCase();
            cursos = cursos.stream()
                    .filter(c -> (c.getNombre() != null && c.getNombre().toLowerCase().contains(q))
                              || (c.getCodigo() != null && c.getCodigo().toLowerCase().contains(q)))
                    .toList();
        }

        List<ModuloFormativo> modulos = (idPrograma != null)
                ? moduloDAO.listarPorProgramaYCiclo(idPrograma, filtroCiclo)
                : moduloDAO.listarTodos();

        request.setAttribute("cursos", cursos);
        request.setAttribute("modulos", modulos);
        request.setAttribute("programas", programas);
        request.setAttribute("selPrograma", idPrograma);
        request.setAttribute("selCiclo", filtroCiclo != null ? filtroCiclo : "");
        request.setAttribute("buscar", filtroBuscar != null ? filtroBuscar : "");
        request.setAttribute("totalCursos", cursos.size());
        // Curso vacío para el modal de alta
        request.setAttribute("cursoForm", new Curso());
        request.setAttribute("abrirModal", false);

        request.getRequestDispatcher("/WEB-INF/views/cursos/lista.jsp").forward(request, response);
    }

    /** AJAX: devuelve JSON con los cursos de un programa+ciclo para menús desplegables. */
    private void responderCursosPorProgramaJson(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        String idProgramaStr = request.getParameter("idPrograma");
        String ciclo = request.getParameter("ciclo");
        int idPrograma = 0;
        try { idPrograma = Integer.parseInt(idProgramaStr != null ? idProgramaStr.trim() : ""); }
        catch (NumberFormatException ignored) {}

        try (PrintWriter out = response.getWriter()) {
            if (idPrograma <= 0) { out.print("[]"); return; }
            List<Curso> lista = cursoDAO.listarPorProgramaYCiclo(idPrograma, ciclo);
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < lista.size(); i++) {
                Curso c = lista.get(i);
                if (i > 0) sb.append(",");
                sb.append("{")
                  .append("\"id\":").append(c.getIdCurso()).append(",")
                  .append("\"codigo\":\"").append(escape(c.getCodigo())).append("\",")
                  .append("\"nombre\":\"").append(escape(c.getNombre())).append("\",")
                  .append("\"ciclo\":\"").append(escape(c.getCiclo())).append("\",")
                  .append("\"semestre\":\"").append(escape(c.getSemestre())).append("\",")
                  .append("\"creditos\":").append(c.getCreditos()).append(",")
                  .append("\"horas\":").append(c.getHorasSemanales())
                  .append("}");
            }
            sb.append("]");
            out.print(sb.toString());
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error AJAX cursos_por_programa: {0}", e.getMessage());
            response.getWriter().print("[]");
        }
    }

    // ── POST ────────────────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        try {
            if ("guardar".equals(accion)) {
                guardar(request, response);
            } else if ("eliminar".equals(accion)) {
                eliminar(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/cursos");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error procesando curso", e);
            Flash.error(request, "Ocurrió un error al procesar el curso.");
            response.sendRedirect(request.getContextPath() + "/cursos");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        int id = parseEntero(request.getParameter("idCurso"), 0);
        boolean esNuevo = (id == 0);

        // ── Leer campos del formulario ──
        int idPrograma   = parseEntero(request.getParameter("idPrograma"), 0);
        String ciclo     = valor(request.getParameter("ciclo"), Curso.CICLO_AMBOS);
        Integer idModulo = parseIntegerNullable(request.getParameter("idModuloFormativo"));
        String codigo    = valor(request.getParameter("codigo"), "").toUpperCase().replaceAll("\\s+", "-");
        String nombre    = valor(request.getParameter("nombre"), "");
        int creditos     = parseEntero(request.getParameter("creditos"), 4);
        int horas        = parseEntero(request.getParameter("horasSemanales"), 6);
        String semestre  = valor(request.getParameter("semestre"), "I Semestre");
        boolean estado   = "1".equals(request.getParameter("estado")) || "true".equalsIgnoreCase(request.getParameter("estado"));

        // ── Validaciones básicas ──
        if (idPrograma <= 0) {
            Flash.error(request, "Debe seleccionar un programa de estudios.");
            response.sendRedirect(request.getContextPath() + "/cursos");
            return;
        }
        if (codigo.isEmpty()) {
            Flash.error(request, "El código del curso no puede estar vacío.");
            response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }
        if (nombre.isEmpty()) {
            Flash.error(request, "El nombre del curso no puede estar vacío.");
            response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }
        if (!List.of(Curso.CICLO_AUXILIAR, Curso.CICLO_TECNICO, Curso.CICLO_AMBOS).contains(ciclo)) {
            Flash.error(request, "El ciclo seleccionado no es válido.");
            response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma);
            return;
        }

        // ── Validar Módulo Formativo si fue proporcionado ──
        if (idModulo != null && idModulo > 0) {
            ModuloFormativo mf = moduloDAO.obtenerPorId(idModulo);
            if (mf == null || !mf.isEstado()) {
                Flash.error(request, "El módulo formativo seleccionado no existe o está inactivo.");
                response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
                return;
            }
            if (mf.getIdPrograma() != idPrograma) {
                Flash.error(request, "El módulo seleccionado no pertenece al programa de estudios del curso.");
                response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
                return;
            }
            // No permitir asignaciones entre ciclos incompatibles ni asumir equivalencias para 'Ambos'
            if (!mf.getCiclo().equalsIgnoreCase(ciclo)) {
                Flash.error(request, "El ciclo del módulo formativo («" + mf.getCiclo() + "») es incompatible con el ciclo del curso («" + ciclo + "»).");
                response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
                return;
            }
        }

        // ── Verificar duplicado en mismo programa+ciclo (código o nombre) ──
        if (cursoDAO.existeCursoEnProgramaCiclo(idPrograma, ciclo, codigo, id)) {
            Flash.error(request, "Ya existe un curso con el código \"" + codigo + "\" en ese programa y ciclo.");
            response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }
        if (cursoDAO.existeNombreEnProgramaCiclo(idPrograma, ciclo, nombre, id)) {
            Flash.error(request, "Ya existe un curso con el nombre \"" + nombre + "\" en ese programa y ciclo.");
            response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }

        // ── Construir objeto ──
        Curso c = esNuevo ? new Curso() : cursoDAO.obtenerPorId(id);
        if (c == null) {
            Flash.error(request, "No se encontró el curso a editar.");
            response.sendRedirect(request.getContextPath() + "/cursos");
            return;
        }

        c.setIdPrograma(idPrograma);
        c.setIdModuloFormativo(idModulo != null && idModulo > 0 ? idModulo : null);
        c.setCiclo(ciclo);
        c.setCodigo(codigo);
        c.setNombre(nombre);
        c.setCreditos(Math.max(1, creditos));
        c.setHorasSemanales(Math.max(1, horas));
        c.setSemestre(semestre);
        c.setEstado(esNuevo || estado);
        if (esNuevo) {
            c.setIdDocente(null);  // asignación de docente se gestiona en módulo de organización académica
            c.setIdPeriodo(null);
        }

        // ── Persistir ──
        boolean ok = esNuevo ? cursoDAO.guardar(c) : cursoDAO.actualizar(c);
        if (ok) {
            Flash.exito(request, (esNuevo ? "Curso registrado" : "Curso actualizado") + " correctamente: " + nombre);
        } else {
            Flash.error(request, "No se pudo " + (esNuevo ? "registrar" : "actualizar") + " el curso. Verifica los datos.");
        }
        response.sendRedirect(request.getContextPath() + "/cursos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = parseEntero(request.getParameter("idCurso"), 0);
        String idProgramaRedir = request.getParameter("idPrograma");
        String cicloRedir = request.getParameter("ciclo");

        if (id <= 0) {
            Flash.error(request, "ID de curso no válido.");
            response.sendRedirect(request.getContextPath() + "/cursos");
            return;
        }
        boolean ok = cursoDAO.desactivar(id);
        if (ok) {
            Flash.exito(request, "Curso desactivado correctamente.");
        } else {
            Flash.advertencia(request, "No se pudo desactivar el curso. Puede que tenga matrículas activas asociadas.");
        }
        String redir = "/cursos";
        if (idProgramaRedir != null && !idProgramaRedir.isBlank())
            redir += "?idPrograma=" + idProgramaRedir + (cicloRedir != null && !cicloRedir.isBlank() ? "&ciclo=" + cicloRedir : "");
        response.sendRedirect(request.getContextPath() + redir);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private int parseEntero(String s, int defecto) {
        try { return (s != null && !s.isBlank()) ? Integer.parseInt(s.trim()) : defecto; }
        catch (NumberFormatException e) { return defecto; }
    }

    private Integer parseIntegerNullable(String s) {
        try { return (s != null && !s.isBlank()) ? Integer.parseInt(s.trim()) : null; }
        catch (NumberFormatException e) { return null; }
    }

    private String valor(String s, String defecto) {
        return (s != null && !s.isBlank()) ? s.trim() : defecto;
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
