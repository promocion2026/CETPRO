package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.ModuloFormativoDAO;
import com.example.plantillaweb.dao.ProgramaDAO;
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
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Gestión administrativa del catálogo de Módulos Formativos.
 * Jerarquía: Programa de estudios -> Ciclo formativo -> Módulo formativo.
 *
 * GET  /modulos                     -> listado con filtros por programa y ciclo
 * GET  /modulos?accion=por_programa -> AJAX JSON de módulos de un programa/ciclo
 * POST /modulos accion=guardar      -> crear o editar módulo formativo
 * POST /modulos accion=cambiar_estado -> activar o desactivar módulo (borrado lógico)
 */
@WebServlet(name = "moduloFormativoServlet", value = {"/modulos", "/modulo"})
public class ModuloFormativoServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ModuloFormativoServlet.class.getName());

    private static final Set<String> CICLOS_VALIDOS = Set.of(
            ModuloFormativo.CICLO_AUXILIAR,
            ModuloFormativo.CICLO_TECNICO,
            ModuloFormativo.CICLO_AMBOS
    );

    private final ModuloFormativoDAO moduloDAO = new ModuloFormativoDAO();
    private final ProgramaDAO programaDAO = new ProgramaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = valor(request.getParameter("accion"), "");

        if ("por_programa".equalsIgnoreCase(accion)) {
            responderModulosJson(request, response);
            return;
        }

        try {
            cargarListaConFiltros(request, response);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error consultando módulos formativos", e);
            Flash.error(request, "No se pudo cargar el catálogo de módulos formativos.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    private void cargarListaConFiltros(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String filtroPrograma = request.getParameter("idPrograma");
        String filtroCiclo    = valor(request.getParameter("ciclo"), "");
        String filtroBuscar   = valor(request.getParameter("q"), "");

        List<Programa> programas = programaDAO.listarConfigurables();

        Integer idPrograma = null;
        try {
            if (filtroPrograma != null && !filtroPrograma.isBlank()) {
                idPrograma = Integer.parseInt(filtroPrograma.trim());
            }
        } catch (NumberFormatException ignored) {}

        // Si no se eligió programa y hay disponibles, seleccionar el primero por defecto
        if (idPrograma == null && !programas.isEmpty()) {
            idPrograma = programas.get(0).getIdPrograma();
        }

        List<ModuloFormativo> modulos = (idPrograma != null)
                ? moduloDAO.listarPorProgramaYCiclo(idPrograma, filtroCiclo)
                : moduloDAO.listarTodos();

        if (!filtroBuscar.isEmpty()) {
            String q = filtroBuscar.toLowerCase();
            modulos = modulos.stream()
                    .filter(m -> (m.getNombre() != null && m.getNombre().toLowerCase().contains(q))
                              || (m.getCodigo() != null && m.getCodigo().toLowerCase().contains(q)))
                    .toList();
        }

        request.setAttribute("modulos", modulos);
        request.setAttribute("programas", programas);
        request.setAttribute("selPrograma", idPrograma);
        request.setAttribute("selCiclo", filtroCiclo);
        request.setAttribute("buscar", filtroBuscar);
        request.setAttribute("totalModulos", modulos.size());

        request.getRequestDispatcher("/WEB-INF/views/modulos/lista.jsp").forward(request, response);
    }

    /** AJAX: devuelve JSON con los módulos de un programa+ciclo para selectores encadenados. */
    private void responderModulosJson(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        int idPrograma = parseEntero(request.getParameter("idPrograma"), 0);
        String ciclo = request.getParameter("ciclo");

        try (PrintWriter out = response.getWriter()) {
            if (idPrograma <= 0) {
                out.print("[]");
                return;
            }
            List<ModuloFormativo> lista = moduloDAO.listarPorProgramaYCiclo(idPrograma, ciclo);
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < lista.size(); i++) {
                ModuloFormativo mf = lista.get(i);
                if (i > 0) sb.append(",");
                sb.append("{")
                  .append("\"id\":").append(mf.getIdModuloFormativo()).append(",")
                  .append("\"codigo\":\"").append(escape(mf.getCodigo())).append("\",")
                  .append("\"nombre\":\"").append(escape(mf.getNombre())).append("\",")
                  .append("\"ciclo\":\"").append(escape(mf.getCiclo())).append("\",")
                  .append("\"orden\":").append(mf.getNumeroOrden()).append(",")
                  .append("\"horas\":").append(mf.getHorasTotales() != null ? mf.getHorasTotales() : "null").append(",")
                  .append("\"creditos\":").append(mf.getCreditosTotales() != null ? mf.getCreditosTotales() : "null")
                  .append("}");
            }
            sb.append("]");
            out.print(sb.toString());
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error AJAX modulos_por_programa: {0}", e.getMessage());
            response.getWriter().print("[]");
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
                response.sendRedirect(request.getContextPath() + "/modulos");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error procesando módulo formativo", e);
            Flash.error(request, "Ocurrió un error al procesar el módulo formativo.");
            response.sendRedirect(request.getContextPath() + "/modulos");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int id = parseEntero(request.getParameter("idModuloFormativo"), 0);
        boolean esNuevo = (id == 0);

        int idPrograma      = parseEntero(request.getParameter("idPrograma"), 0);
        String ciclo        = valor(request.getParameter("ciclo"), ModuloFormativo.CICLO_AMBOS);
        String codigo       = valor(request.getParameter("codigo"), "").toUpperCase().replaceAll("\\s+", "-");
        String nombre       = valor(request.getParameter("nombre"), "");
        int numeroOrden     = parseEntero(request.getParameter("numeroOrden"), 1);
        Integer horas       = parseIntegerNullable(request.getParameter("horasTotales"));
        Integer creditos    = parseIntegerNullable(request.getParameter("creditosTotales"));
        boolean estado      = "1".equals(request.getParameter("estado")) || "true".equalsIgnoreCase(request.getParameter("estado"));

        // Validaciones obligatorias
        if (idPrograma <= 0) {
            Flash.error(request, "Debe seleccionar un programa de estudios.");
            response.sendRedirect(request.getContextPath() + "/modulos");
            return;
        }
        if (!CICLOS_VALIDOS.contains(ciclo)) {
            Flash.error(request, "El ciclo formativo seleccionado no es válido.");
            response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma);
            return;
        }
        if (codigo.isEmpty() || codigo.length() > 20) {
            Flash.error(request, "El código del módulo formativo es obligatorio (máximo 20 caracteres).");
            response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }
        if (nombre.isEmpty() || nombre.length() > 150) {
            Flash.error(request, "El nombre del módulo formativo es obligatorio (máximo 150 caracteres).");
            response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }
        if (numeroOrden <= 0) {
            numeroOrden = 1;
        }
        if (horas != null && horas < 0) {
            Flash.error(request, "Las horas totales no pueden ser un valor negativo.");
            response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }
        if (creditos != null && creditos < 0) {
            Flash.error(request, "Los créditos totales no pueden ser un valor negativo.");
            response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }

        // Validación de duplicados dentro del mismo programa y ciclo
        if (moduloDAO.existeCodigoEnProgramaCiclo(idPrograma, ciclo, codigo, id)) {
            Flash.error(request, "Ya existe un módulo formativo con el código \"" + codigo + "\" en este programa y ciclo.");
            response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }
        if (moduloDAO.existeNombreEnProgramaCiclo(idPrograma, ciclo, nombre, id)) {
            Flash.error(request, "Ya existe un módulo formativo con el nombre \"" + nombre + "\" en este programa y ciclo.");
            response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
            return;
        }

        ModuloFormativo mf = esNuevo ? new ModuloFormativo() : moduloDAO.obtenerPorId(id);
        if (mf == null) {
            Flash.error(request, "No se encontró el módulo formativo a editar.");
            response.sendRedirect(request.getContextPath() + "/modulos");
            return;
        }

        mf.setIdPrograma(idPrograma);
        mf.setCiclo(ciclo);
        mf.setCodigo(codigo);
        mf.setNombre(nombre);
        mf.setNumeroOrden(numeroOrden);
        mf.setHorasTotales(horas);
        mf.setCreditosTotales(creditos);
        mf.setEstado(esNuevo || estado);

        boolean ok = esNuevo ? moduloDAO.guardar(mf) : moduloDAO.actualizar(mf);
        if (ok) {
            Flash.exito(request, (esNuevo ? "Módulo formativo registrado" : "Módulo formativo actualizado") + ": " + nombre);
        } else {
            Flash.error(request, "No se pudo " + (esNuevo ? "registrar" : "actualizar") + " el módulo formativo.");
        }

        response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idPrograma + "&ciclo=" + ciclo);
    }

    private void cambiarEstado(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        int id = parseEntero(request.getParameter("idModuloFormativo"), 0);
        String nuevoEstadoStr = request.getParameter("nuevoEstado");
        boolean nuevoEstado = "1".equals(nuevoEstadoStr) || "true".equalsIgnoreCase(nuevoEstadoStr);
        String idProgramaRedir = valor(request.getParameter("idPrograma"), "");
        String cicloRedir = valor(request.getParameter("ciclo"), "");

        if (id <= 0) {
            Flash.error(request, "ID de módulo no válido.");
            response.sendRedirect(request.getContextPath() + "/modulos");
            return;
        }

        ModuloFormativo mf = moduloDAO.obtenerPorId(id);
        if (mf == null) {
            Flash.error(request, "El módulo formativo no existe.");
            response.sendRedirect(request.getContextPath() + "/modulos");
            return;
        }

        boolean ok = moduloDAO.cambiarEstado(id, nuevoEstado);
        if (ok) {
            Flash.exito(request, "Módulo \"" + mf.getNombre() + "\" " + (nuevoEstado ? "activado" : "desactivado") + " correctamente.");
        } else {
            Flash.error(request, "No se pudo cambiar el estado del módulo.");
        }

        response.sendRedirect(request.getContextPath() + "/modulos?idPrograma=" + idProgramaRedir + "&ciclo=" + cicloRedir);
    }

    private static int parseEntero(String s, int def) {
        try { return (s != null && !s.isBlank()) ? Integer.parseInt(s.trim()) : def; }
        catch (NumberFormatException e) { return def; }
    }

    private static Integer parseIntegerNullable(String s) {
        try {
            return (s != null && !s.isBlank()) ? Integer.parseInt(s.trim()) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String valor(String s, String def) {
        return (s != null && !s.isBlank()) ? s.trim() : def;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}
