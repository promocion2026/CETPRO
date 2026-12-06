package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.DocumentoDAO;
import com.example.plantillaweb.dao.EstudianteDAO;
import com.example.plantillaweb.dao.PeriodoDAO;
import com.example.plantillaweb.dao.ProgramaDAO;
import com.example.plantillaweb.dao.SolicitudMatriculaDAO;
import com.example.plantillaweb.model.DocumentoEstudiante;
import com.example.plantillaweb.model.Estudiante;
import com.example.plantillaweb.model.PeriodoAcademico;
import com.example.plantillaweb.model.Programa;
import com.example.plantillaweb.model.SolicitudMatricula;
import com.example.plantillaweb.model.Usuario;
import com.example.plantillaweb.service.DocumentoStorageService;
import com.example.plantillaweb.service.DocumentoStorageService.DocumentValidationException;
import com.example.plantillaweb.service.DocumentoStorageService.StoredFile;
import com.example.plantillaweb.service.DocumentoStorageService.ValidatedFile;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controlador paralelo y limpio para el nuevo módulo de Registro de Matrícula (/matricula-v2).
 * Reutiliza los DAO, modelos, servicios de almacenamiento y filtros de seguridad existentes.
 */
@WebServlet(name = "matriculaV2Servlet", value = { "/matricula-v2" })
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 50
)
public class MatriculaV2Servlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(MatriculaV2Servlet.class.getName());

    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final ProgramaDAO programaDAO = new ProgramaDAO();
    private final PeriodoDAO periodoDAO = new PeriodoDAO();
    private final SolicitudMatriculaDAO solicitudDAO = new SolicitudMatriculaDAO();
    private final DocumentoDAO documentoDAO = new DocumentoDAO();
    private final DocumentoStorageService storageService = new DocumentoStorageService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        if ("constancia".equalsIgnoreCase(accion)) {
            mostrarConstancia(request, response);
            return;
        }

        try {
            List<Programa> programas = programaDAO.listarTodos();
            List<PeriodoAcademico> periodos = periodoDAO.listarPeriodos();
            List<Estudiante> estudiantes = estudianteDAO.listarTodos();
            request.setAttribute("programas", programas);
            request.setAttribute("periodos", periodos);
            request.setAttribute("estudiantes", estudiantes);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error cargando catálogos en MatriculaV2Servlet", e);
            Flash.error(request, "No se pudieron cargar los catálogos académicos desde SQL Server.");
        }

        request.getRequestDispatcher("/WEB-INF/views/matriculas-v2/registro.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        System.out.println("[DIAG-MATRICULA-V2] Inicio doPost URI=" + request.getRequestURI() + " accion=" + request.getParameter("accion"));

        boolean esMultipart = request.getContentType() != null
                && request.getContentType().toLowerCase(Locale.ROOT).startsWith("multipart/");
        Collection<Part> parts = null;
        Map<String, ValidatedFile> documentosValidados = new LinkedHashMap<>();

        try {
            if (esMultipart) {
                parts = request.getParts();
                for (Part part : parts) {
                    if (part.getName() != null && part.getName().startsWith("doc_")) {
                        String nombreSubido = part.getSubmittedFileName();
                        boolean tieneArchivo = (nombreSubido != null && !nombreSubido.isBlank()) || part.getSize() > 0;
                        if (tieneArchivo) {
                            documentosValidados.put(part.getName(), storageService.validarPart(part));
                        }
                    }
                }
            }
        } catch (IllegalStateException exLimite) {
            LOG.log(Level.WARNING, "Archivo excedió el límite multipart en MatriculaV2Servlet: {0}", exLimite.getMessage());
            Flash.error(request, "Uno de los archivos supera el tamaño máximo permitido (10 MB por archivo / 50 MB total).");
            response.sendRedirect(request.getContextPath() + "/matricula-v2");
            return;
        } catch (DocumentValidationException exVal) {
            LOG.log(Level.WARNING, "Documento rechazado en MatriculaV2Servlet: {0}", exVal.getMessage());
            Flash.error(request, exVal.getMessage());
            response.sendRedirect(request.getContextPath() + "/matricula-v2");
            return;
        }

        String tipoMatricula = leerParametro(request, parts, "tipoMatricula", "Primer Ingreso");
        int idPrograma = parseIntSafe(leerParametro(request, parts, "idPrograma", "0"), 0);
        int idPeriodo = parseIntSafe(leerParametro(request, parts, "idPeriodo", "0"), 0);
        String turno = leerParametro(request, parts, "turno", "Mañana");
        String modalidad = leerParametro(request, parts, "modalidad", "Presencial");
        String ciclo = leerParametro(request, parts, "ciclo", "I");
        String montoStr = leerParametro(request, parts, "monto", "0.00");
        String descuentoStr = leerParametro(request, parts, "descuento", "0.00");
        String medioPago = leerParametro(request, parts, "medioPago", "Efectivo");
        String codigoOperacion = leerParametro(request, parts, "codigoOperacion", "");
        String estadoPago = leerParametro(request, parts, "estadoPago", "Pendiente");
        String estadoMatricula = leerParametro(request, parts, "estadoMatricula", "Matriculada");
        String observaciones = leerParametro(request, parts, "observaciones", "");

        if (idPrograma <= 0 || idPeriodo <= 0) {
            Flash.error(request, "Debes seleccionar un programa y un periodo académico válidos.");
            response.sendRedirect(request.getContextPath() + "/matricula-v2");
            return;
        }

        int idEstudiante = 0;
        try {
            if ("Primer Ingreso".equalsIgnoreCase(tipoMatricula)) {
                String dni = leerParametro(request, parts, "documento", "");
                String nombres = leerParametro(request, parts, "nombres", "");
                String apellidoPaterno = leerParametro(request, parts, "apellidoPaterno", "");
                String apellidoMaterno = leerParametro(request, parts, "apellidoMaterno", "");
                String telefono = leerParametro(request, parts, "telefono", "");
                String correo = leerParametro(request, parts, "correo", "");
                String direccion = leerParametro(request, parts, "direccion", "");

                if (dni.length() < 8 || nombres.isBlank() || apellidoPaterno.isBlank()) {
                    Flash.error(request, "Completa DNI (mínimo 8 dígitos), nombres y apellido paterno.");
                    response.sendRedirect(request.getContextPath() + "/matricula-v2");
                    return;
                }

                Estudiante existente = estudianteDAO.buscarPorDni(dni);
                if (existente != null && existente.getIdEstudiante() > 0) {
                    idEstudiante = existente.getIdEstudiante();
                } else {
                    Estudiante nuevo = new Estudiante();
                    nuevo.setTipoDocumento("DNI");
                    nuevo.setNumeroDocumento(dni);
                    nuevo.setNombres(nombres);
                    nuevo.setApellidoPaterno(apellidoPaterno);
                    nuevo.setApellidoMaterno(apellidoMaterno);
                    nuevo.setTelefono(telefono);
                    nuevo.setEmail(correo);
                    nuevo.setDireccion(direccion);
                    nuevo.setEstado(true);
                    idEstudiante = estudianteDAO.guardar(nuevo);
                }
            } else {
                idEstudiante = parseIntSafe(leerParametro(request, parts, "idEstudianteExistente", "0"), 0);
                if (idEstudiante <= 0) {
                    Flash.error(request, "Para Ratificación debes seleccionar un estudiante existente.");
                    response.sendRedirect(request.getContextPath() + "/matricula-v2");
                    return;
                }
            }

            Usuario usuario = (Usuario) request.getSession().getAttribute("usuario");
            int idUsuarioRegistro = (usuario != null) ? usuario.getIdUsuario() : 1;

            int idMatricula = solicitudDAO.registrarMatriculaAvanzada(
                    idEstudiante,
                    idPrograma,
                    idPeriodo,
                    0,
                    tipoMatricula,
                    ciclo,
                    modalidad,
                    turno,
                    null,
                    0,
                    montoStr,
                    descuentoStr,
                    medioPago,
                    codigoOperacion,
                    estadoPago,
                    estadoMatricula,
                    observaciones,
                    "sofia.svg",
                    "",
                    idUsuarioRegistro
            );

            if (idMatricula <= 0) {
                System.out.println("[DIAG-MATRICULA-V2] Matricula no guardada (idMatricula=" + idMatricula + ")");
                Flash.error(request, "No se pudo guardar la matrícula en SQL Server.");
                response.sendRedirect(request.getContextPath() + "/matricula-v2");
                return;
            }
            System.out.println("[DIAG-MATRICULA-V2] Matricula guardada OK idMatricula=" + idMatricula);

            List<String> guardados = new ArrayList<>();
            try {
                for (Map.Entry<String, ValidatedFile> entry : documentosValidados.entrySet()) {
                    StoredFile stored = storageService.guardar(entry.getValue());
                    guardados.add(stored.nombreGuardado());

                    DocumentoEstudiante doc = new DocumentoEstudiante();
                    doc.setIdEstudiante(idEstudiante);
                    doc.setIdMatricula(idMatricula);
                    doc.setNombreRequisito(entry.getKey());
                    doc.setNombreOriginal(stored.nombreOriginal());
                    doc.setNombreArchivo(stored.nombreGuardado());
                    doc.setRutaArchivo(stored.rutaCompleta());
                    doc.setTipoMime(stored.mimeType());
                    doc.setTamanioBytes(stored.tamanioBytes());
                    doc.setEstado("Presentado");
                    documentoDAO.registrarDocumento(doc);
                }
            } catch (Exception exDoc) {
                for (String nombre : guardados) {
                    storageService.eliminarSilencioso(nombre);
                }
                LOG.log(Level.SEVERE, "Error guardando documentos en MatriculaV2Servlet", exDoc);
                Flash.error(request, "La matrícula se registró, pero ocurrió un error al guardar los documentos adjuntos.");
                response.sendRedirect(request.getContextPath() + "/matricula-v2?accion=constancia&id=" + idMatricula);
                return;
            }

            Flash.exito(request, "Matrícula registrada correctamente en SQL Server.");
            System.out.println("[DIAG-MATRICULA-V2] Redirigiendo a constancia idMatricula=" + idMatricula);
            response.sendRedirect(request.getContextPath() + "/matricula-v2?accion=constancia&id=" + idMatricula);
        } catch (SQLException e) {
            System.out.println("[DIAG-MATRICULA-V2] Error SQL en doPost: " + e.getClass().getName() + " - " + e.getMessage());
            LOG.log(Level.SEVERE, "Error SQL en MatriculaV2Servlet", e);
            Flash.error(request, "Error de base de datos al registrar la matrícula: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/matricula-v2");
        }
    }

    private void mostrarConstancia(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int idMatricula = parseIntSafe(request.getParameter("id"), 0);
        System.out.println("[DIAG-MATRICULA-V2] Consultando constancia URI=" + request.getRequestURI() + " idMatricula=" + idMatricula);
        if (idMatricula <= 0) {
            response.sendRedirect(request.getContextPath() + "/matricula-v2");
            return;
        }
        try {
            SolicitudMatricula matricula = solicitudDAO.obtenerMatriculaPorId(idMatricula);
            System.out.println("[DIAG-MATRICULA-V2] Constancia encontrada=" + (matricula != null));
            request.setAttribute("matricula", matricula);
        } catch (SQLException e) {
            System.out.println("[DIAG-MATRICULA-V2] Error SQL al cargar constancia: " + e.getClass().getName() + " - " + e.getMessage());
            LOG.log(Level.SEVERE, "Error cargando constancia en MatriculaV2Servlet", e);
            Flash.error(request, "No se pudo cargar la constancia de matrícula.");
        }
        try {
            request.getRequestDispatcher("/WEB-INF/views/matriculas-v2/constancia.jsp").forward(request, response);
        } catch (Exception exJsp) {
            System.out.println("[DIAG-MATRICULA-V2] Error al renderizar constancia.jsp: " + exJsp.getClass().getName() + " - " + exJsp.getMessage());
            throw exJsp;
        }
    }

    private String leerParametro(HttpServletRequest request, Collection<Part> parts, String nombre, String defecto)
            throws IOException {
        String val = request.getParameter(nombre);
        if (val != null) {
            return val.trim();
        }
        if (parts != null) {
            for (Part p : parts) {
                if (nombre.equals(p.getName())) {
                    String contenido = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
                    return contenido.isEmpty() ? defecto : contenido;
                }
            }
        }
        return defecto;
    }

    private int parseIntSafe(String valor, int defecto) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return defecto;
        }
    }
}
