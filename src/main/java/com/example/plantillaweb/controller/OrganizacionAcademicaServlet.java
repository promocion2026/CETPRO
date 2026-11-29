package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.*;
import com.example.plantillaweb.model.*;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador para la Organización Académica y Exportación de Estudiantes a Excel.
 * CETPRO Nuestra Señora de las Mercedes.
 */
@WebServlet(name = "organizacionAcademicaServlet", value = {"/academico", "/academico/organizacion", "/academico/exportar"})
public class OrganizacionAcademicaServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(OrganizacionAcademicaServlet.class.getName());

    private final ProgramaDAO programaDAO = new ProgramaDAO();
    private final PeriodoDAO periodoDAO = new PeriodoDAO();
    private final CursoDAO cursoDAO = new CursoDAO();
    private final DocenteDAO docenteDAO = new DocenteDAO();
    private final EstudianteDAO estudianteDAO = new EstudianteDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String accion = request.getParameter("accion");
        boolean esExportacion = "/academico/exportar".equals(path) || "exportar".equalsIgnoreCase(accion);

        // 1. Obtener parámetros de filtro
        Integer idPrograma = parseInteger(request.getParameter("idPrograma"));
        Integer anio = parseInteger(request.getParameter("anio"));
        Integer idPeriodo = parseInteger(request.getParameter("idPeriodo"));
        Integer idCurso = parseInteger(request.getParameter("idCurso"));
        Integer idDocente = parseInteger(request.getParameter("idDocente"));
        String estadoEstudiante = request.getParameter("estado");

        try {
            // 2. Cargar listas maestras para los combos de filtrado
            List<Programa> programas = programaDAO.listarConfigurables();
            List<Integer> anios = periodoDAO.listarAniosAcademicos();
            List<Docente> docentes = docenteDAO.listarTodos();

            // Si no se eligió programa por defecto, usar el primero
            if ((idPrograma == null || idPrograma <= 0) && !programas.isEmpty()) {
                idPrograma = programas.get(0).getIdPrograma();
            }

            // Cargar periodos del año o del programa
            List<PeriodoAcademico> periodos;
            if (anio != null && anio > 0) {
                periodos = periodoDAO.listarPeriodosPorAnio(anio);
            } else {
                periodos = periodoDAO.listarPeriodos();
            }

            // Cargar cursos del programa seleccionado
            List<Curso> cursos = (idPrograma != null && idPrograma > 0)
                    ? cursoDAO.listarPorProgramaYPeriodo(idPrograma, idPeriodo)
                    : cursoDAO.listarTodos();

            // 3. Consultar estudiantes con todos los filtros combinados
            List<Estudiante> estudiantes = estudianteDAO.listarConFiltrosAvanzados(
                    idPrograma, anio, idPeriodo, idCurso, idDocente, estadoEstudiante);

            // 4. Si la petición es de exportación, generar archivo descargable Excel (CSV con BOM)
            if (esExportacion) {
                exportarEstudiantesExcel(response, estudiantes, idPrograma, anio, idPeriodo, idCurso, idDocente, estadoEstudiante);
                return;
            }

            // 5. Enviar información a la vista
            request.setAttribute("programas", programas);
            request.setAttribute("anios", anios);
            request.setAttribute("periodos", periodos);
            request.setAttribute("cursos", cursos);
            request.setAttribute("docentes", docentes);
            request.setAttribute("estudiantes", estudiantes);

            // Enviar filtros seleccionados de vuelta a la vista
            request.setAttribute("selPrograma", idPrograma);
            request.setAttribute("selAnio", anio);
            request.setAttribute("selPeriodo", idPeriodo);
            request.setAttribute("selCurso", idCurso);
            request.setAttribute("selDocente", idDocente);
            request.setAttribute("selEstado", estadoEstudiante);

            // Metadatos descriptivos
            request.setAttribute("totalEstudiantesEncontrados", estudiantes.size());
            request.setAttribute("totalCursosPrograma", cursos.size());

            request.getRequestDispatcher("/WEB-INF/views/academico/organizacion.jsp").forward(request, response);

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error en Organización Académica", e);
            Flash.error(request, "Error consultando los datos académicos: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    /**
     * Genera una descarga compatible con Microsoft Excel (CSV con UTF-8 BOM).
     * Incluye los criterios de filtrado aplicados y la nómina oficial.
     */
    private void exportarEstudiantesExcel(
            HttpServletResponse response,
            List<Estudiante> estudiantes,
            Integer idPrograma,
            Integer anio,
            Integer idPeriodo,
            Integer idCurso,
            Integer idDocente,
            String estado) throws IOException {

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = "Estudiantes_CETPRO_Mercedes_" + timestamp + ".csv";

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        try (PrintWriter writer = new PrintWriter(response.getOutputStream(), true, StandardCharsets.UTF_8)) {
            // Escribir Byte Order Mark (BOM) UTF-8 para que Excel lo abra con tildes y caracteres correctos
            response.getOutputStream().write(0xEF);
            response.getOutputStream().write(0xBB);
            response.getOutputStream().write(0xBF);

            // Encabezado institucional
            writer.println("CETPRO NUESTRA SEÑORA DE LAS MERCEDES - HUANCAYO");
            writer.println("REPORTE OFICIAL DE ESTUDIANTES Y ORGANIZACIÓN ACADÉMICA");
            writer.println("Fecha de Emisión:," + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            writer.println("");

            // Criterios de filtrado utilizados
            writer.println("--- CRITERIOS DE FILTRADO UTILIZADOS ---");
            writer.println("Programa / Carrera:," + resolverNombrePrograma(idPrograma));
            writer.println("Año Académico:," + (anio != null && anio > 0 ? anio : "Todos los años"));
            writer.println("Periodo Académico:," + resolverNombrePeriodo(idPeriodo));
            writer.println("Curso / Módulo:," + resolverNombreCurso(idCurso));
            writer.println("Docente Responsable:," + resolverNombreDocente(idDocente));
            writer.println("Estado del Estudiante:," + (estado != null && !estado.isBlank() ? estado : "Todos los estados"));
            writer.println("Total de Registros Encontrados:," + estudiantes.size());
            writer.println("");

            // Encabezados de columnas
            writer.println("N°,Tipo Doc,N° Documento,Apellido Paterno,Apellido Materno,Nombres,Sexo,Teléfono,Correo Electrónico,Dirección,Distrito,Provincia,Departamento,Estado");

            // Filas de datos
            int index = 1;
            for (Estudiante e : estudiantes) {
                StringBuilder row = new StringBuilder();
                row.append(index++).append(",");
                row.append(escaparCsv(e.getTipoDocumento())).append(",");
                row.append(escaparCsv(e.getNumeroDocumento())).append(",");
                row.append(escaparCsv(e.getApellidoPaterno())).append(",");
                row.append(escaparCsv(e.getApellidoMaterno())).append(",");
                row.append(escaparCsv(e.getNombres())).append(",");
                row.append(escaparCsv(e.getSexo())).append(",");
                row.append(escaparCsv(e.getTelefono())).append(",");
                row.append(escaparCsv(e.getEmail())).append(",");
                row.append(escaparCsv(e.getDireccion())).append(",");
                row.append(escaparCsv(e.getDistrito())).append(",");
                row.append(escaparCsv(e.getProvincia())).append(",");
                row.append(escaparCsv(e.getDepartamento())).append(",");
                row.append(e.isEstado() ? "Activo" : "Inactivo");
                writer.println(row.toString());
            }

            if (estudiantes.isEmpty()) {
                writer.println(",,NO SE ENCONTRARON ESTUDIANTES CON LOS FILTROS ESPECIFICADOS,,,,,,,,,,");
            }
        }
    }

    private String escaparCsv(String valor) {
        if (valor == null) return "";
        String v = valor.trim();
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private String resolverNombrePrograma(Integer id) {
        if (id == null || id <= 0) return "Todos los programas";
        try {
            Programa p = programaDAO.obtenerPorId(id);
            return p != null ? p.getNombre() : "ID: " + id;
        } catch (Exception ignored) {
            return "ID: " + id;
        }
    }

    private String resolverNombrePeriodo(Integer id) {
        if (id == null || id <= 0) return "Todos los periodos";
        try {
            PeriodoAcademico p = periodoDAO.obtenerPeriodoPorId(id);
            return p != null ? p.getCodigo() + " - " + p.getNombre() : "ID: " + id;
        } catch (Exception ignored) {
            return "ID: " + id;
        }
    }

    private String resolverNombreCurso(Integer id) {
        if (id == null || id <= 0) return "Todos los cursos y módulos";
        try {
            Curso c = cursoDAO.obtenerPorId(id);
            return c != null ? c.getCodigo() + " - " + c.getNombre() : "ID: " + id;
        } catch (Exception ignored) {
            return "ID: " + id;
        }
    }

    private String resolverNombreDocente(Integer id) {
        if (id == null || id <= 0) return "Todos los docentes";
        try {
            Docente d = docenteDAO.obtenerPorId(id);
            return d != null ? d.getNombre() + " " + d.getApellido() + " (DNI: " + d.getDni() + ")" : "ID: " + id;
        } catch (Exception ignored) {
            return "ID: " + id;
        }
    }

    private Integer parseInteger(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
