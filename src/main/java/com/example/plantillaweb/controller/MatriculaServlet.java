package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.AuditoriaDAO;
import com.example.plantillaweb.dao.CursoDAO;
import com.example.plantillaweb.dao.DocenteDAO;
import com.example.plantillaweb.dao.DocumentoDAO;
import com.example.plantillaweb.dao.EstudianteDAO;
import com.example.plantillaweb.dao.PeriodoDAO;
import com.example.plantillaweb.dao.ProgramaDAO;
import com.example.plantillaweb.dao.RequisitoDAO;
import com.example.plantillaweb.dao.SolicitudMatriculaDAO;
import com.example.plantillaweb.model.Curso;
import com.example.plantillaweb.model.Docente;
import com.example.plantillaweb.model.DocumentoEstudiante;
import com.example.plantillaweb.model.Estudiante;
import com.example.plantillaweb.model.MatriculaCurso;
import com.example.plantillaweb.model.PeriodoAcademico;
import com.example.plantillaweb.model.Programa;
import com.example.plantillaweb.model.RequisitoAcademico;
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
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controlador de la sección "Gestión de Matrículas".
 * Soporta dos flujos institucionales completos:
 * 1. Primera Matrícula (Estudiantes nuevos con consulta DNI / RENIEC)
 * 2. Ratificación de Matrícula (Estudiantes regulares / continuidad)
 */
@WebServlet(name = "matriculaServlet", value = { "/matricula", "/matriculas", "/matricula/*" })
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, // 2 MB
        maxFileSize = 1024 * 1024 * 10, // 10 MB por archivo
        maxRequestSize = 1024 * 1024 * 50 // 50 MB total
)
public class MatriculaServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(MatriculaServlet.class.getName());
    private final SolicitudMatriculaDAO solicitudDAO = new SolicitudMatriculaDAO();
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAO();
    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final ProgramaDAO programaDAO = new ProgramaDAO();
    private final PeriodoDAO periodoDAO = new PeriodoDAO();
    private final DocenteDAO docenteDAO = new DocenteDAO();
    private final CursoDAO cursoDAO = new CursoDAO();
    private final RequisitoDAO requisitoDAO = new RequisitoDAO();
    private final DocumentoDAO documentoDAO = new DocumentoDAO();
    private final DocumentoStorageService storageService = new DocumentoStorageService();

    public static class VencimientoItem {
        private String titulo;
        private String subtitulo;
        private String fecha;
        private boolean alerta;
        private String claseTarjeta;
        private String claseFecha;

        public VencimientoItem(String titulo, String subtitulo, String fecha, boolean alerta, String claseTarjeta,
                String claseFecha) {
            this.titulo = titulo;
            this.subtitulo = subtitulo;
            this.fecha = fecha;
            this.alerta = alerta;
            this.claseTarjeta = claseTarjeta;
            this.claseFecha = claseFecha;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getSubtitulo() {
            return subtitulo;
        }

        public String getFecha() {
            return fecha;
        }

        public boolean isAlerta() {
            return alerta;
        }

        public String getClaseTarjeta() {
            return claseTarjeta;
        }

        public String getClaseFecha() {
            return claseFecha;
        }
    }

    public static class MatriculaVisual {
        private int id;
        private String estudiante;
        private String avatar;
        private String programa;
        private String periodo;
        private String fechaTexto;
        private String monto;
        private String estado;
        private String claseEstado;
        private String tipoMatricula;
        private int cursosJalados;
        private String fotoCarnet;
        private String cursosSeleccionadosTexto;
        private String dni = "";

        public MatriculaVisual(int id, String estudiante, String avatar, String programa, String periodo,
                String fechaTexto, String monto, String estado, String claseEstado) {
            this(id, estudiante, avatar, programa, periodo, fechaTexto, monto, estado, claseEstado, "Primer Ingreso", 0,
                    avatar, "");
        }

        public MatriculaVisual(int id, String estudiante, String avatar, String programa, String periodo,
                String fechaTexto, String monto, String estado, String claseEstado,
                String tipoMatricula, int cursosJalados, String fotoCarnet, String cursosSeleccionadosTexto) {
            this.id = id;
            this.estudiante = estudiante;
            this.avatar = avatar;
            this.programa = programa;
            this.periodo = periodo;
            this.fechaTexto = fechaTexto;
            this.monto = monto;
            this.estado = estado;
            this.claseEstado = claseEstado;
            this.tipoMatricula = tipoMatricula != null ? tipoMatricula : "Primer Ingreso";
            this.cursosJalados = cursosJalados;
            this.fotoCarnet = fotoCarnet != null ? fotoCarnet : avatar;
            this.cursosSeleccionadosTexto = cursosSeleccionadosTexto != null ? cursosSeleccionadosTexto : "";
        }

        public int getId() {
            return id;
        }

        public String getEstudiante() {
            return estudiante;
        }

        public String getAvatar() {
            return avatar;
        }

        public String getPrograma() {
            return programa;
        }

        public String getPeriodo() {
            return periodo;
        }

        public String getFechaTexto() {
            return fechaTexto;
        }

        public String getMonto() {
            return monto;
        }

        public String getEstado() {
            return estado;
        }

        public String getDni() {
            return dni;
        }

        public void setDni(String dni) {
            this.dni = dni != null ? dni : "";
        }

        public String getClaseEstado() {
            return claseEstado;
        }

        public String getTipoMatricula() {
            return tipoMatricula;
        }

        public int getCursosJalados() {
            return cursosJalados;
        }

        public String getFotoCarnet() {
            return fotoCarnet;
        }

        public String getCursosSeleccionadosTexto() {
            return cursosSeleccionadosTexto;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        String pathInfo = request.getPathInfo();

        // 0. Acceso controlado a documentos almacenados fuera del webroot
        if ("documento".equalsIgnoreCase(accion) || "ver_documento".equalsIgnoreCase(accion)
                || "descargar_documento".equalsIgnoreCase(accion)) {
            servirDocumentoSeguro(request, response);
            return;
        }

        // 1. AJAX: Consultar DNI (RENIEC / Base de Datos con autocompletado total)
        if ("consultar_dni".equalsIgnoreCase(accion) || "consultarDni".equalsIgnoreCase(accion)
                || "api_dni".equalsIgnoreCase(accion) || "validar_dni".equalsIgnoreCase(accion)) {
            response.setContentType("application/json;charset=UTF-8");
            String dni = request.getParameter("dni");
            if (dni != null)
                dni = dni.trim();

            StringBuilder sb = new StringBuilder("{");
            Estudiante est = null;
            if (dni != null && !dni.isBlank()) {
                try {
                    est = estudianteDAO.buscarPorDni(dni);
                } catch (SQLException ex) {
                    LOG.log(Level.WARNING, "Error buscando DNI en BD local: {0}", ex.getMessage());
                }
            }

            if (est != null) {
                sb.append("\"success\":true,")
                        .append("\"encontrado\":true,")
                        .append("\"origen\":\"BD_LOCAL\",")
                        .append("\"existe\":true,")
                        .append("\"idEstudiante\":").append(est.getIdEstudiante()).append(",")
                        .append("\"dni\":\"").append(escapeJson(est.getNumeroDocumento())).append("\",")
                        .append("\"nombres\":\"").append(escapeJson(est.getNombres())).append("\",")
                        .append("\"apellidoPaterno\":\"").append(escapeJson(est.getApellidoPaterno())).append("\",")
                        .append("\"apellidoMaterno\":\"")
                        .append(escapeJson(est.getApellidoMaterno() != null ? est.getApellidoMaterno() : ""))
                        .append("\",")
                        .append("\"nombre\":\"").append(escapeJson(est.getNombreCompleto())).append("\",")
                        .append("\"nombreCompleto\":\"").append(escapeJson(est.getNombreCompleto())).append("\",")
                        .append("\"fechaNacimiento\":\"")
                        .append(est.getFechaNacimiento() != null ? est.getFechaNacimiento().toString() : "")
                        .append("\",")
                        .append("\"edad\":").append(est.getEdad()).append(",")
                        .append("\"sexo\":\"").append(escapeJson(est.getSexo() != null ? est.getSexo() : ""))
                        .append("\",")
                        .append("\"telefono\":\"")
                        .append(escapeJson(est.getTelefono() != null ? est.getTelefono() : "")).append("\",")
                        .append("\"email\":\"").append(escapeJson(est.getEmail() != null ? est.getEmail() : ""))
                        .append("\",")
                        .append("\"direccion\":\"")
                        .append(escapeJson(est.getDireccion() != null ? est.getDireccion() : "")).append("\",")
                        .append("\"distrito\":\"")
                        .append(escapeJson(est.getDistrito() != null ? est.getDistrito() : "")).append("\",")
                        .append("\"provincia\":\"")
                        .append(escapeJson(est.getProvincia() != null ? est.getProvincia() : "")).append("\",")
                        .append("\"departamento\":\"")
                        .append(escapeJson(est.getDepartamento() != null ? est.getDepartamento() : "")).append("\",")
                        .append("\"apoderadoNombres\":\"")
                        .append(escapeJson(est.getApoderadoNombres() != null ? est.getApoderadoNombres() : ""))
                        .append("\",")
                        .append("\"apoderadoParentesco\":\"")
                        .append(escapeJson(est.getApoderadoParentesco() != null ? est.getApoderadoParentesco() : ""))
                        .append("\",")
                        .append("\"apoderadoTelefono\":\"")
                        .append(escapeJson(est.getApoderadoTelefono() != null ? est.getApoderadoTelefono() : ""))
                        .append("\",")
                        .append("\"avatar\":\"")
                        .append(escapeJson(est.getAvatar() != null ? est.getAvatar() : "sofia.svg")).append("\"");
            } else {
                // Consultar en servicio en línea RENIEC
                ReniecResultado ren = consultarServicioReniec(dni);
                if (ren != null && ren.encontrado) {
                    sb.append("\"success\":true,")
                            .append("\"encontrado\":true,")
                            .append("\"origen\":\"RENIEC\",")
                            .append("\"existe\":false,")
                            .append("\"dni\":\"").append(escapeJson(dni != null ? dni : "")).append("\",")
                            .append("\"nombres\":\"").append(escapeJson(ren.nombres)).append("\",")
                            .append("\"apellidoPaterno\":\"").append(escapeJson(ren.apellidoPaterno)).append("\",")
                            .append("\"apellidoMaterno\":\"").append(escapeJson(ren.apellidoMaterno)).append("\",")
                            .append("\"nombre\":\"").append(escapeJson(ren.nombreCompleto())).append("\",")
                            .append("\"nombreCompleto\":\"").append(escapeJson(ren.nombreCompleto())).append("\"");
                } else {
                    sb.append("\"success\":false,")
                            .append("\"encontrado\":false,")
                            .append("\"origen\":\"NO_ENCONTRADO\",")
                            .append("\"existe\":false,")
                            .append("\"dni\":\"").append(escapeJson(dni != null ? dni : "")).append("\",")
                            .append("\"mensaje\":\"DNI no registrado previamente ni encontrado en consulta en línea. Ingrese los nombres manualmente.\"");
                }
            }
            sb.append("}");
            try (PrintWriter out = response.getWriter()) {
                out.print(sb.toString());
            }
            return;
        }

        // 2. AJAX: Buscar estudiante para Ratificación de Matrícula (DNI, Código o
        // Nombre)
        if ("buscar_estudiante".equalsIgnoreCase(accion)) {
            response.setContentType("application/json;charset=UTF-8");
            String termino = request.getParameter("termino");
            StringBuilder json = new StringBuilder("[");
            try {
                if (termino != null && !termino.isBlank()) {
                    List<Estudiante> encontrados = estudianteDAO.buscarPorTermino(termino.trim());
                    for (int i = 0; i < encontrados.size(); i++) {
                        Estudiante e = encontrados.get(i);
                        List<SolicitudMatricula> hist = solicitudDAO.obtenerHistorialPorEstudiante(e.getIdEstudiante());
                        List<DocumentoEstudiante> docs = documentoDAO.listarPorEstudiante(e.getIdEstudiante());

                        String progAnt = "";
                        String perAnt = "";
                        int cursosJalados = 0;
                        if (!hist.isEmpty()) {
                            SolicitudMatricula ult = hist.get(0);
                            progAnt = ult.getNombrePrograma() != null ? ult.getNombrePrograma() : "";
                            perAnt = ult.getNombrePeriodo() != null ? ult.getNombrePeriodo() : "";
                            cursosJalados = ult.getCursosRecuperacion();
                        }

                        if (i > 0)
                            json.append(",");
                        json.append("{")
                                .append("\"idEstudiante\":").append(e.getIdEstudiante()).append(",")
                                .append("\"dni\":\"").append(escapeJson(e.getNumeroDocumento())).append("\",")
                                .append("\"nombres\":\"").append(escapeJson(e.getNombres())).append("\",")
                                .append("\"apellidoPaterno\":\"").append(escapeJson(e.getApellidoPaterno()))
                                .append("\",")
                                .append("\"apellidoMaterno\":\"")
                                .append(escapeJson(e.getApellidoMaterno() != null ? e.getApellidoMaterno() : ""))
                                .append("\",")
                                .append("\"nombreCompleto\":\"").append(escapeJson(e.getNombreCompleto())).append("\",")
                                .append("\"telefono\":\"")
                                .append(escapeJson(e.getTelefono() != null ? e.getTelefono() : "")).append("\",")
                                .append("\"email\":\"").append(escapeJson(e.getEmail() != null ? e.getEmail() : ""))
                                .append("\",")
                                .append("\"direccion\":\"")
                                .append(escapeJson(e.getDireccion() != null ? e.getDireccion() : "")).append("\",")
                                .append("\"avatar\":\"")
                                .append(escapeJson(e.getAvatar() != null ? e.getAvatar() : "sofia.svg")).append("\",")
                                .append("\"programaAnterior\":\"").append(escapeJson(progAnt)).append("\",")
                                .append("\"periodoAnterior\":\"").append(escapeJson(perAnt)).append("\",")
                                .append("\"cursosJalados\":").append(cursosJalados).append(",")
                                .append("\"totalMatriculas\":").append(e.getTotalMatriculas()).append(",")
                                .append("\"documentosRegistrados\":").append(docs.size())
                                .append("}");
                    }
                }
            } catch (SQLException e) {
                LOG.log(Level.WARNING, "Error al buscar estudiante: {0}", e.getMessage());
            }
            json.append("]");
            try (PrintWriter out = response.getWriter()) {
                out.print(json.toString());
            }
            return;
        }

        // 3. Certificado Oficial / Constancia de Matrícula Imprimible
        if ("constancia".equalsIgnoreCase(accion) || "certificado".equalsIgnoreCase(accion)) {
            String idStr = request.getParameter("id");
            int idMat = 0;
            try {
                if (idStr != null && !idStr.isBlank()) {
                    idMat = Integer.parseInt(idStr.trim());
                }
            } catch (Exception ignored) {
            }

            SolicitudMatricula mat = null;
            List<MatriculaCurso> cursos = new ArrayList<>();
            if (idMat > 0) {
                try {
                    mat = solicitudDAO.obtenerMatriculaPorId(idMat);
                    cursos = cursoDAO.listarPorMatricula(idMat);
                } catch (SQLException e) {
                    LOG.log(Level.WARNING, "Error al cargar datos para certificado de matrícula: {0}", e.getMessage());
                }
            }

            request.setAttribute("matricula", mat);
            request.setAttribute("cursosMatriculados", cursos);
            request.setAttribute("idMatricula", idMat > 0 ? idMat : idStr);
            request.getRequestDispatcher("/WEB-INF/views/matriculas/constancia.jsp").forward(request, response);
            return;
        }

        // 4. Formulario de Nueva Matrícula (Paso a paso con datos reales)
        if ("nueva".equalsIgnoreCase(accion) || "registro".equalsIgnoreCase(accion) || "nuevo".equalsIgnoreCase(accion)
                || (pathInfo != null && (pathInfo.contains("registro") || pathInfo.contains("nueva")))) {
            try {
                request.setAttribute("listaProgramas", programaDAO.listarConOfertaActiva());
                request.setAttribute("listaPeriodos", periodoDAO.listarPeriodos());
                request.setAttribute("listaDocentes", docenteDAO.listarTodos());
                request.setAttribute("listaCursos", cursoDAO.listarTodos());
                request.setAttribute("listaRequisitos", requisitoDAO.listarTodos());
            } catch (Exception e) {
                LOG.log(Level.WARNING, "Error cargando datos para nueva matrícula: {0}", e.getMessage());
            }
            request.getRequestDispatcher("/WEB-INF/views/matriculas/registro.jsp").forward(request, response);
            return;
        }

        // 5. Lista General de Matrículas (datos reales desde BD)
        String buscar = request.getParameter("q");
        String periodo = request.getParameter("periodo");
        String programa = request.getParameter("programa");
        String estado = request.getParameter("estado");

        List<MatriculaVisual> todas = new ArrayList<>();

        // Cargar matrículas reales de base de datos
        try {
            List<SolicitudMatricula> dbList = solicitudDAO.listarMatriculasCompletas();
            if (dbList != null && !dbList.isEmpty()) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.forLanguageTag("es-ES"));
                for (SolicitudMatricula s : dbList) {
                    String clase = resolverClaseEstado(s.getEstadoSolicitud());

                    MatriculaVisual mv = new MatriculaVisual(
                            s.getIdMatricula(),
                            s.getNombreEstudiante() != null ? s.getNombreEstudiante() : "Sin nombre",
                            s.getAvatar(),
                            s.getNombrePrograma() != null ? s.getNombrePrograma() : "Sin programa",
                            s.getNombrePeriodo() != null ? s.getNombrePeriodo() : "Sin periodo",
                            s.getFechaSolicitud() != null ? s.getFechaSolicitud().format(fmt) : "—",
                            s.getMontoPago() != null ? "S/ " + s.getMontoPago() : "S/ 0.00",
                            resolverEstadoMostrar(s.getEstadoSolicitud()),
                            clase);
                    mv.setDni(s.getDocumentoEstudiante());
                    todas.add(mv);
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error cargando matrículas de BD: {0}", e.getMessage());
        }

        // KPIs reales desde base de datos
        int totalMatriculasKPI = todas.size();
        int completadasKPI = 0;
        int pendientesKPI = 0;
        String montoTotalKPI = "S/ 0.00";
        try {
            totalMatriculasKPI = solicitudDAO.contarTotalMatriculas();
            completadasKPI = solicitudDAO.contarMatriculasActivas();
            pendientesKPI = solicitudDAO.contarMatriculasPendientes();
            java.math.BigDecimal monto = solicitudDAO.sumarMontoRecaudado();
            montoTotalKPI = "S/ " + String.format("%,.2f", monto);
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error calculando KPIs: {0}", e.getMessage());
        }

        // Cargar listas dinámicas para filtros
        try {
            request.setAttribute("listaProgramasFiltro", programaDAO.listarActivos());
            request.setAttribute("listaPeriodosFiltro", periodoDAO.listarPeriodos());
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Error cargando filtros: {0}", e.getMessage());
        }

        request.setAttribute("matriculas", todas);
        request.setAttribute("totalRegistros", todas.size());
        request.setAttribute("totalMatriculas", totalMatriculasKPI);
        request.setAttribute("completadas", completadasKPI);
        request.setAttribute("pendientes", pendientesKPI);
        request.setAttribute("montoTotal", montoTotalKPI);
        request.setAttribute("q", buscar);
        request.setAttribute("periodoSeleccionado", periodo);
        request.setAttribute("programaSeleccionado", programa);
        request.setAttribute("estadoSeleccionado", estado);

        request.getRequestDispatcher("/WEB-INF/views/matriculas/lista.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        System.out.println("[DIAG-MATRICULA] Inicio doPost");
        boolean esMultipart = request.getContentType() != null
                && request.getContentType().toLowerCase(Locale.ROOT).startsWith("multipart/");
        Collection<Part> parts = null;
        String accion = null;
        try {
            if (esMultipart) {
                System.out.println("[DIAG-MATRICULA] Iniciando request.getParts()");
                parts = request.getParts();
                System.out.println("[DIAG-MATRICULA] request.getParts() completado. Total partes=" + parts.size());
            }
            accion = request.getParameter("accion");
            if (accion == null && esMultipart) {
                Part accionPart = request.getPart("accion");
                if (accionPart != null) {
                    accion = new String(accionPart.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
                }
            }
            System.out.println("[DIAG-MATRICULA] accion=" + accion);
        } catch (IllegalStateException exLimite) {
            System.out.println("[DIAG-MATRICULA] Error limite al leer accion: " + exLimite.getClass().getName() + " - " + exLimite.getMessage());
            LOG.log(Level.WARNING, "Archivo adjunto excedió el límite multipart configurado: {0}", exLimite.getMessage());
            Flash.error(request, "Uno de los archivos supera el tamaño máximo permitido (10 MB por archivo / 50 MB total).");
            response.sendRedirect(request.getContextPath() + "/matricula?accion=nueva");
            return;
        }

        if ("guardar".equals(accion)) {
            // 0. Validar TODOS los archivos doc_* ANTES de escribir en la base de datos
            Map<String, ValidatedFile> documentosValidados = new LinkedHashMap<>();
            if (esMultipart && parts != null) {
                try {
                    for (Part part : parts) {
                        if (part.getName() != null && part.getName().startsWith("doc_")) {
                            String nombreSubido = part.getSubmittedFileName();
                            boolean seSeleccionoArchivo = (nombreSubido != null && !nombreSubido.isBlank()) || part.getSize() > 0;
                            if (seSeleccionoArchivo) {
                                documentosValidados.put(part.getName(), storageService.validarPart(part));
                            }
                        }
                    }
                    System.out.println("[DIAG-MATRICULA] Documentos validados=" + documentosValidados.size());
                } catch (IllegalStateException exLimite) {
                    System.out.println("[DIAG-MATRICULA] Error limite en getParts(): " + exLimite.getClass().getName() + " - " + exLimite.getMessage());
                    LOG.log(Level.WARNING, "Carga multipart excedió el límite permitido: {0}", exLimite.getMessage());
                    Flash.error(request, "Uno de los archivos supera el tamaño máximo permitido (10 MB por archivo / 50 MB total).");
                    response.sendRedirect(request.getContextPath() + "/matricula?accion=nueva");
                    return;
                } catch (DocumentValidationException exVal) {
                    System.out.println("[DIAG-MATRICULA] Error validacion documento: " + exVal.getClass().getName() + " - " + exVal.getMessage());
                    LOG.log(Level.WARNING, "Archivo de matrícula rechazado por validación: {0}", exVal.getMessage());
                    Flash.error(request, exVal.getMessage());
                    response.sendRedirect(request.getContextPath() + "/matricula?accion=nueva");
                    return;
                }
            }
            String tipoMatricula = request.getParameter("tipoMatricula");
            if (tipoMatricula == null || tipoMatricula.isBlank())
                tipoMatricula = "Primer Ingreso";

            String estudiante = request.getParameter("estudiante");
            String nombres = request.getParameter("nombres");
            String apellidoPaterno = request.getParameter("apellidoPaterno");
            String apellidoMaterno = request.getParameter("apellidoMaterno");
            String documento = request.getParameter("documento");
            String fechaNacStr = request.getParameter("fechaNacimiento");
            String edadStr = request.getParameter("edad");
            String sexo = request.getParameter("sexo");
            String direccion = request.getParameter("direccion");
            String departamento = request.getParameter("departamento");
            String provincia = request.getParameter("provincia");
            String distrito = request.getParameter("distrito");
            String telefono = request.getParameter("telefono");
            String email = request.getParameter("email");
            String avatar = request.getParameter("avatar");

            String apoderadoNombres = request.getParameter("apoderadoNombres");
            String apoderadoParentesco = request.getParameter("apoderadoParentesco");
            String apoderadoTelefono = request.getParameter("apoderadoTelefono");

            String programa = request.getParameter("programa");
            String ciclo = request.getParameter("ciclo");
            String periodo = request.getParameter("periodo");
            String turno = request.getParameter("turno");
            String modalidad = request.getParameter("modalidad");
            String docenteStr = request.getParameter("docente");
            String cursosTexto = request.getParameter("cursosSeleccionados");

            String monto = request.getParameter("monto");
            String descuento = request.getParameter("descuento");
            String medioPago = request.getParameter("medioPago");
            String codigoOperacion = request.getParameter("codigoOperacion");
            String estadoPago = request.getParameter("estadoPago");
            String estadoMatricula = request.getParameter("estadoMatricula");
            String observaciones = request.getParameter("observacion");
            String fotoCarnet = request.getParameter("fotoCarnet");

            if (avatar == null || avatar.isBlank())
                avatar = "sofia.svg";
            if (fotoCarnet == null || fotoCarnet.isBlank())
                fotoCarnet = avatar;
            if (ciclo == null || ciclo.isBlank())
                ciclo = "Técnico";
            if (turno == null || turno.isBlank())
                turno = "Mañana";
            if (modalidad == null || modalidad.isBlank())
                modalidad = "Presencial";
            if (estadoMatricula == null || estadoMatricula.isBlank())
                estadoMatricula = "Matriculada";
            if (estadoPago == null || estadoPago.isBlank())
                estadoPago = "Pagado";
            if (monto == null || monto.isBlank())
                monto = "S/ 300.00";
            if (descuento == null || descuento.isBlank())
                descuento = "0.00";
            if (cursosTexto == null)
                cursosTexto = "";

            int cursosJalados = 0;
            try {
                String cj = request.getParameter("cursosJalados");
                if (cj != null && !cj.isBlank())
                    cursosJalados = Integer.parseInt(cj.trim());
            } catch (Exception ignored) {
            }

            int idMatriculaFinal = 0;
            int idEstudiante = 0;

            try {
                Usuario usuarioActual = (Usuario) request.getSession().getAttribute("usuario");
                int idUsuarioReg = (usuarioActual != null) ? usuarioActual.getIdUsuario() : 1;

                // ── CASO A: RATIFICACIÓN (Estudiante existente sin duplicar) ──
                if (tipoMatricula.toLowerCase().contains("ratifica")) {
                    String idExistenteStr = request.getParameter("idEstudianteExistente");
                    if (idExistenteStr != null && !idExistenteStr.isBlank()) {
                        try {
                            idEstudiante = Integer.parseInt(idExistenteStr.trim());
                        } catch (Exception ignored) {
                        }
                    } else if (documento != null && !documento.isBlank()) {
                        Estudiante exist = estudianteDAO.buscarPorDni(documento.trim());
                        if (exist != null)
                            idEstudiante = exist.getIdEstudiante();
                    }
                    if (idEstudiante <= 0) {
                        Flash.error(request, "Para ratificar matrícula debe seleccionar un estudiante registrado válido.");
                        response.sendRedirect(request.getContextPath() + "/matricula?accion=nuevo");
                        return;
                    }
                    if (estudiante == null || estudiante.isBlank()) {
                        Estudiante e = estudianteDAO.buscarPorId(idEstudiante);
                        if (e != null)
                            estudiante = e.getNombreCompleto();
                    }
                }
                // ── CASO B: PRIMERA MATRÍCULA (Estudiante nuevo) ──
                else {
                    if (documento != null && !documento.isBlank()) {
                        Estudiante estExistente = estudianteDAO.buscarPorDni(documento.trim());
                        if (estExistente != null) {
                            idEstudiante = estExistente.getIdEstudiante();
                            estudiante = estExistente.getNombreCompleto();
                        } else {
                            Estudiante nuevoEst = new Estudiante();
                            if (nombres != null && !nombres.isBlank()) {
                                nuevoEst.setNombres(nombres.trim());
                                nuevoEst.setApellidoPaterno(apellidoPaterno != null ? apellidoPaterno.trim() : "");
                                nuevoEst.setApellidoMaterno(apellidoMaterno != null ? apellidoMaterno.trim() : "");
                            } else if (estudiante != null && !estudiante.isBlank()) {
                                String[] partes = estudiante.trim().split(" ");
                                nuevoEst.setNombres(partes.length > 0 ? partes[0] : estudiante);
                                nuevoEst.setApellidoPaterno(partes.length > 1 ? partes[1] : "");
                                nuevoEst.setApellidoMaterno(partes.length > 2 ? partes[2] : "");
                            } else {
                                nuevoEst.setNombres("Estudiante");
                                nuevoEst.setApellidoPaterno("Nuevo");
                            }

                            nuevoEst.setTipoDocumento("DNI");
                            nuevoEst.setNumeroDocumento(documento.trim());

                            if (fechaNacStr != null && !fechaNacStr.isBlank()) {
                                try {
                                    nuevoEst.setFechaNacimiento(LocalDate.parse(fechaNacStr.trim()));
                                } catch (Exception ex) {
                                    nuevoEst.setFechaNacimiento(LocalDate.of(2000, 1, 1));
                                }
                            } else {
                                nuevoEst.setFechaNacimiento(LocalDate.of(2000, 1, 1));
                            }

                            try {
                                if (edadStr != null && !edadStr.isBlank())
                                    nuevoEst.setEdad(Integer.parseInt(edadStr.trim()));
                            } catch (Exception ignored) {
                            }

                            nuevoEst.setSexo(sexo != null ? sexo : "No especificado");
                            nuevoEst.setDireccion(direccion != null ? direccion : "Huancayo");
                            nuevoEst.setDistrito(distrito != null ? distrito : "Huancán");
                            nuevoEst.setProvincia(provincia != null ? provincia : "Huancayo");
                            nuevoEst.setDepartamento(departamento != null ? departamento : "Junín");
                            nuevoEst.setTelefono(telefono != null ? telefono : "");
                            nuevoEst.setEmail(email != null ? email : "estudiante@cetpronsm.edu.pe");
                            nuevoEst.setAvatar(avatar);
                            nuevoEst.setApoderadoNombres(apoderadoNombres);
                            nuevoEst.setApoderadoParentesco(apoderadoParentesco);
                            nuevoEst.setApoderadoTelefono(apoderadoTelefono);
                            nuevoEst.setEstado(true);

                            idEstudiante = estudianteDAO.guardar(nuevoEst);
                            if (idEstudiante <= 0) {
                                Flash.error(request, "No se pudo registrar el estudiante en la base de datos.");
                                response.sendRedirect(request.getContextPath() + "/matricula?accion=nuevo");
                                return;
                            }
                            estudiante = nuevoEst.getNombreCompleto();
                        }
                    }
                }
                if (idEstudiante <= 0) {
                    Flash.error(request, "Debe ingresar o seleccionar un estudiante válido.");
                    response.sendRedirect(request.getContextPath() + "/matricula?accion=nuevo");
                    return;
                }

                // Resolver ID Programa
                int idProg = 1;
                List<Programa> progs = programaDAO.listarConOfertaActiva();
                for (Programa p : progs) {
                    if (programa != null && (p.getNombre().equalsIgnoreCase(programa)
                            || p.getNombre().toLowerCase().contains(programa.toLowerCase())
                            || programa.toLowerCase().contains(p.getNombre().toLowerCase()))) {
                        idProg = p.getIdPrograma();
                        programa = p.getNombre();
                        break;
                    }
                }

                // Resolver ID Periodo
                int idPer = 1;
                List<PeriodoAcademico> pers = periodoDAO.listarPeriodos();
                for (PeriodoAcademico p : pers) {
                    if (periodo != null
                            && (p.getCodigo().equalsIgnoreCase(periodo) || p.getNombre().contains(periodo))) {
                        idPer = p.getIdPeriodo();
                        periodo = p.getCodigo();
                        break;
                    }
                }

                // Resolver ID Docente General
                Integer idDoc = null;
                if (docenteStr != null && !docenteStr.isBlank()) {
                    try {
                        idDoc = Integer.parseInt(docenteStr.trim());
                    } catch (Exception ignored) {
                    }
                }

                // Procesar lista detallada de cursos con docentes asignados
                String[] cursosSeleccionadosIds = request.getParameterValues("cursoId");
                List<MatriculaCurso> listaCursosMatriculados = new ArrayList<>();
                StringBuilder cursosTextoDetalle = new StringBuilder();

                if (cursosSeleccionadosIds != null && cursosSeleccionadosIds.length > 0) {
                    for (String cIdStr : cursosSeleccionadosIds) {
                        try {
                            int cId = Integer.parseInt(cIdStr.trim());
                            String docIdStr = request.getParameter("docenteCurso_" + cId);
                            String tipoCur = request.getParameter("tipoCursado_" + cId);
                            Integer docIdCurso = (docIdStr != null && !docIdStr.isBlank() && !docIdStr.equals("0"))
                                    ? Integer.parseInt(docIdStr.trim())
                                    : idDoc;

                            MatriculaCurso mc = new MatriculaCurso();
                            mc.setIdCurso(cId);
                            mc.setIdDocente(docIdCurso);
                            mc.setTipoCursado(tipoCur != null && !tipoCur.isBlank() ? tipoCur : "Regular");
                            mc.setEstado("Matriculado");
                            listaCursosMatriculados.add(mc);

                            if (cursosTextoDetalle.length() > 0)
                                cursosTextoDetalle.append(", ");
                            cursosTextoDetalle.append(cId);
                        } catch (Exception exCur) {
                            LOG.log(Level.FINE, "Error procesando curso: {0}", exCur.getMessage());
                        }
                    }
                }

                if (cursosTexto == null || cursosTexto.isBlank()) {
                    cursosTexto = cursosTextoDetalle.toString();
                }

                // Verificar que no exista una matrícula vigente duplicada en el mismo período
                if (solicitudDAO.existeMatriculaActivaEnPeriodo(idEstudiante, idPer)) {
                    Flash.error(request, "El estudiante ya cuenta con una matrícula vigente en el período " + periodo + ".");
                    response.sendRedirect(request.getContextPath() + "/matricula");
                    return;
                }

                // Registro transaccional en SQL Server
                idMatriculaFinal = solicitudDAO.registrarMatriculaAvanzada(
                        idEstudiante,
                        idProg,
                        idPer,
                        1,
                        tipoMatricula,
                        ciclo,
                        modalidad,
                        turno,
                        idDoc,
                        cursosJalados,
                        monto,
                        descuento,
                        medioPago != null ? medioPago : "Efectivo en Caja",
                        codigoOperacion != null ? codigoOperacion : "OP-" + System.currentTimeMillis(),
                        estadoPago,
                        estadoMatricula,
                        observaciones != null ? observaciones : "Inscripción regular validada",
                        fotoCarnet,
                        listaCursosMatriculados,
                        cursosTexto,
                        idUsuarioReg);

                // Procesar y almacenar archivos adjuntos ya validados fuera del webroot
                if (!documentosValidados.isEmpty()) {
                    List<String> archivosGuardadosEnDisco = new ArrayList<>();
                    try {
                        for (Map.Entry<String, ValidatedFile> entry : documentosValidados.entrySet()) {
                            StoredFile stored = storageService.guardar(entry.getValue());
                            archivosGuardadosEnDisco.add(stored.nombreGuardado());

                            DocumentoEstudiante docModel = new DocumentoEstudiante();
                            docModel.setIdEstudiante(idEstudiante);
                            docModel.setIdMatricula(idMatriculaFinal > 0 ? idMatriculaFinal : null);
                            docModel.setNombreRequisito(entry.getKey());
                            docModel.setNombreOriginal(stored.nombreOriginal());
                            docModel.setNombreArchivo(stored.nombreGuardado());
                            docModel.setRutaArchivo(stored.rutaCompleta());
                            docModel.setTipoMime(stored.mimeType());
                            docModel.setTamanioBytes(stored.tamanioBytes());
                            docModel.setEstado("Presentado");
                            documentoDAO.registrarDocumento(docModel);
                        }
                        System.out.println("[DIAG-MATRICULA] Documentos guardados=" + archivosGuardadosEnDisco.size());
                    } catch (Exception exDoc) {
                        System.out.println("[DIAG-MATRICULA] Error guardando documentos: " + exDoc.getClass().getName() + " - " + exDoc.getMessage() + " | causa=" + (exDoc.getCause() != null ? exDoc.getCause().getClass().getName() + ": " + exDoc.getCause().getMessage() : "null"));
                        for (String nombreGuardado : archivosGuardadosEnDisco) {
                            storageService.eliminarSilencioso(nombreGuardado);
                        }
                        LOG.log(Level.SEVERE, "Error crítico almacenando documentos de matrícula", exDoc);
                        Flash.error(request, "No se pudieron almacenar los documentos adjuntos de forma segura. Intenta nuevamente.");
                        response.sendRedirect(request.getContextPath() + "/matricula?accion=nueva");
                        return;
                    }
                }

            } catch (Exception e) {
                System.out.println("[DIAG-MATRICULA] Error BD matricula: " + e.getClass().getName() + " - " + e.getMessage() + " | causa=" + (e.getCause() != null ? e.getCause().getClass().getName() + ": " + e.getCause().getMessage() : "null"));
                LOG.log(Level.SEVERE, "Error registrando matrícula en base de datos", e);
                Flash.error(request, "No se pudo completar el registro de matrícula en la base de datos. Intenta nuevamente.");
                response.sendRedirect(request.getContextPath() + "/matricula?accion=nueva");
                return;
            }

            if (idMatriculaFinal <= 0) {
                System.out.println("[DIAG-MATRICULA] idMatriculaFinal <= 0, redirigiendo con error");
                Flash.error(request, "No se pudo guardar la matrícula en SQL Server. Intenta nuevamente.");
                response.sendRedirect(request.getContextPath() + "/matricula?accion=nueva");
                return;
            }
            System.out.println("[DIAG-MATRICULA] Matricula guardada OK, preparando respuesta final");

            Usuario uReg = (Usuario) request.getSession().getAttribute("usuario");
            auditoriaDAO.registrar("matricula", "CREAR", idMatriculaFinal,
                    "Matrícula registrada (" + tipoMatricula + ") para estudiante ID=" + idEstudiante + ", programa=" + programa,
                    uReg != null ? uReg.getIdUsuario() : null, request.getRemoteAddr());

            Flash.exito(request, "¡Matrícula guardada en base de datos (" + tipoMatricula + ") para: "
                    + (estudiante != null ? estudiante : "el estudiante") + "!");
            response.sendRedirect(request.getContextPath() + "/matricula?accion=constancia&id=" + idMatriculaFinal);
            return;
        } else if ("cambiar_estado".equals(accion)) {
            String idStr = request.getParameter("id");
            String nuevoEstado = request.getParameter("nuevoEstado");
            if (idStr != null && nuevoEstado != null && !nuevoEstado.isBlank()) {
                // Validar que el estado sea uno de los permitidos
                List<String> estadosValidos = List.of("Activa", "Matriculada", "Completada",
                        "Pendiente", "En Proceso", "Cancelada", "Retirada");
                if (!estadosValidos.contains(nuevoEstado)) {
                    Flash.error(request, "Estado no válido: " + nuevoEstado);
                } else {
                    try {
                        int idMat = Integer.parseInt(idStr.trim());
                        String[] infoPrev = solicitudDAO.obtenerIdSolicitudYEstadoPorMatricula(idMat);
                        boolean actualizado = solicitudDAO.cambiarEstadoMatricula(idMat, nuevoEstado);
                        if (actualizado) {
                            Usuario u = (Usuario) request.getSession().getAttribute("usuario");
                            Integer idUsr = u != null ? u.getIdUsuario() : null;
                            auditoriaDAO.registrar("matricula", "CAMBIAR_ESTADO", idMat,
                                    "Estado actualizado a: " + nuevoEstado,
                                    idUsr, request.getRemoteAddr());
                            if (infoPrev != null) {
                                String motivo = request.getParameter("motivo");
                                auditoriaDAO.registrarHistorialEstado(
                                        Integer.parseInt(infoPrev[0]), infoPrev[1], nuevoEstado,
                                        (motivo != null && !motivo.isBlank()) ? motivo : "Cambio de estado desde gestión de matrículas",
                                        idUsr);
                            }
                            Flash.exito(request, "Estado actualizado a: " + nuevoEstado);
                        } else {
                            Flash.error(request, "No se encontró la matrícula con ID " + idMat);
                        }
                    } catch (NumberFormatException e) {
                        Flash.error(request, "ID de matrícula inválido.");
                    } catch (SQLException e) {
                        LOG.log(Level.SEVERE, "Error al cambiar estado de matrícula: {0}", e.getMessage());
                        Flash.error(request, "Error al actualizar el estado.");
                    }
                }
            } else {
                Flash.error(request, "Debe indicar el ID y el nuevo estado.");
            }
            response.sendRedirect(request.getContextPath() + "/matricula");
        }
    }

    private static String escapeJson(String texto) {
        if (texto == null)
            return "";
        return texto.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Resuelve la clase CSS para un estado de matrícula.
     */
    private static String resolverClaseEstado(String estado) {
        if (estado == null) return "status-pendiente";
        String e = estado.toLowerCase();
        if (e.contains("completad") || e.contains("activa") || e.contains("matriculada"))
            return "status-completada";
        if (e.contains("pendiente"))
            return "status-pendiente";
        if (e.contains("proceso") || e.contains("revision"))
            return "status-en-proceso";
        if (e.contains("cancelad") || e.contains("retirad"))
            return "status-cancelada";
        return "status-pendiente";
    }

    /**
     * Normaliza el texto del estado para mostrar en la interfaz.
     */
    private static String resolverEstadoMostrar(String estado) {
        if (estado == null) return "Pendiente";
        return switch (estado) {
            case "Activa", "Matriculada" -> "Activa";
            case "Completada" -> "Completada";
            case "Pendiente" -> "Pendiente";
            case "En Proceso" -> "En Proceso";
            case "Cancelada" -> "Cancelada";
            case "Retirada" -> "Retirada";
            default -> estado;
        };
    }

    private static class ReniecResultado {
        boolean encontrado = false;
        String nombres = "";
        String apellidoPaterno = "";
        String apellidoMaterno = "";

        String nombreCompleto() {
            return (nombres + " " + apellidoPaterno + " " + (apellidoMaterno != null ? apellidoMaterno : "")).trim();
        }
    }

    private static final java.util.Map<String, ReniecResultado> DNI_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    private ReniecResultado consultarServicioReniec(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            return null;
        }

        // 0. Comprobar caché local en memoria para respuesta instantánea (0 ms)
        if (DNI_CACHE.containsKey(dni)) {
            return DNI_CACHE.get(dni);
        }

        // 1. Intentar con token apis.net.pe si está configurado en variables de entorno
        // o propiedades
        String apiToken = System.getenv("APIS_NET_PE_TOKEN");
        if (apiToken == null || apiToken.isBlank()) {
            apiToken = System.getenv("RENIEC_TOKEN");
        }
        if (apiToken == null || apiToken.isBlank()) {
            apiToken = System.getProperty("apis.net.pe.token");
        }

        if (apiToken != null && !apiToken.isBlank()) {
            try {
                HttpClient client = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(3))
                        .build();

                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create("https://api.apis.net.pe/v2/reniec/dni?numero=" + dni))
                        .header("Accept", "application/json")
                        .header("Authorization", "Bearer " + apiToken.trim())
                        .timeout(Duration.ofSeconds(3))
                        .GET()
                        .build();

                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 200 && resp.body() != null) {
                    String b = resp.body();
                    ReniecResultado res = new ReniecResultado();
                    res.nombres = capitalizar(extraerCampoJson(b, "nombres"));
                    res.apellidoPaterno = capitalizar(extraerCampoJson(b, "apellidoPaterno"));
                    res.apellidoMaterno = capitalizar(extraerCampoJson(b, "apellidoMaterno"));
                    if (res.nombres.isBlank()) {
                        res.nombres = capitalizar(extraerCampoJson(b, "nombre"));
                    }
                    if (!res.nombres.isBlank() && (!res.apellidoPaterno.isBlank() || !res.apellidoMaterno.isBlank())) {
                        res.encontrado = true;
                        DNI_CACHE.put(dni, res);
                        return res;
                    }
                }
            } catch (Exception ex) {
                LOG.log(Level.FINE, "Error en consulta apis.net.pe: {0}", ex.getMessage());
            }
        }

        // 2. Consulta en vivo mediante servicio público institucional de validación DNI
        try {
            CookieManager cookieManager = new CookieManager();
            cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);

            HttpClient client = HttpClient.newBuilder()
                    .cookieHandler(cookieManager)
                    .followRedirects(HttpClient.Redirect.ALWAYS)
                    .connectTimeout(Duration.ofSeconds(4))
                    .build();

            HttpRequest req1 = HttpRequest.newBuilder()
                    .uri(URI.create("https://eldni.com/pe/buscar-por-dni"))
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();

            HttpResponse<String> resp1 = client.send(req1, HttpResponse.BodyHandlers.ofString());
            String token = "";
            if (resp1.statusCode() == 200 && resp1.body() != null) {
                Matcher mToken = Pattern.compile("name=[\"']_token[\"']\\s+value=[\"']([^\"']+)[\"']")
                        .matcher(resp1.body());
                if (mToken.find()) {
                    token = mToken.group(1);
                }
            }

            String postBody = "dni=" + URLEncoder.encode(dni, StandardCharsets.UTF_8)
                    + "&_token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);

            HttpRequest req2 = HttpRequest.newBuilder()
                    .uri(URI.create("https://eldni.com/pe/buscar-datos-por-dni"))
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Referer", "https://eldni.com/pe/buscar-por-dni")
                    .header("Origin", "https://eldni.com")
                    .timeout(Duration.ofSeconds(5))
                    .POST(HttpRequest.BodyPublishers.ofString(postBody))
                    .build();

            HttpResponse<String> resp2 = client.send(req2, HttpResponse.BodyHandlers.ofString());
            if (resp2.statusCode() == 200 && resp2.body() != null) {
                String html = resp2.body();
                ReniecResultado res = new ReniecResultado();
                res.nombres = capitalizar(extraerValorInput(html, "nombres"));
                res.apellidoPaterno = capitalizar(extraerValorInput(html, "apellidop"));
                res.apellidoMaterno = capitalizar(extraerValorInput(html, "apellidom"));

                if (!res.nombres.isBlank() && (!res.apellidoPaterno.isBlank() || !res.apellidoMaterno.isBlank())) {
                    res.encontrado = true;
                    DNI_CACHE.put(dni, res);
                    return res;
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.WARNING, "Error en consulta en línea RENIEC: {0}", ex.getMessage());
        }

        return null;
    }

    private static String extraerValorInput(String html, String id) {
        if (html == null)
            return "";
        Pattern p1 = Pattern.compile("<input[^>]+id=[\"']" + Pattern.quote(id) + "[\"'][^>]+value=[\"']([^\"']*)[\"']",
                Pattern.CASE_INSENSITIVE);
        Matcher m1 = p1.matcher(html);
        if (m1.find())
            return m1.group(1).trim();

        Pattern p2 = Pattern.compile("<input[^>]+value=[\"']([^\"']*)[\"'][^>]+id=[\"']" + Pattern.quote(id) + "[\"']",
                Pattern.CASE_INSENSITIVE);
        Matcher m2 = p2.matcher(html);
        if (m2.find())
            return m2.group(1).trim();

        return "";
    }

    private static String capitalizar(String texto) {
        if (texto == null || texto.isBlank())
            return "";
        String[] partes = texto.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : partes) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }

    private static String extraerCampoJson(String json, String campo) {
        if (json == null)
            return "";
        String clave = "\"" + campo + "\":";
        int idx = json.indexOf(clave);
        if (idx == -1)
            return "";
        int start = idx + clave.length();
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '\"')) {
            start++;
        }
        int end = start;
        while (end < json.length() && json.charAt(end) != '\"' && json.charAt(end) != ',' && json.charAt(end) != '}') {
            end++;
        }
        return json.substring(start, end).trim();
    }

    /**
     * Sirve de forma controlada un documento almacenado fuera del webroot sin exponer rutas físicas.
     */
    private void servirDocumentoSeguro(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idParam = request.getParameter("id");
        int idDocumento;
        try {
            idDocumento = Integer.parseInt(idParam != null ? idParam.trim() : "");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identificador de documento inválido.");
            return;
        }

        DocumentoEstudiante doc = documentoDAO.obtenerPorId(idDocumento);
        if (doc == null || doc.getNombreArchivo() == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Documento no encontrado.");
            return;
        }

        Path archivo = storageService.resolverArchivoSeguro(doc.getNombreArchivo());
        if (archivo == null) {
            LOG.log(Level.WARNING, "Archivo físico no encontrado o bloqueado para idDocumento={0}", idDocumento);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "El archivo solicitado no está disponible.");
            return;
        }

        String mime = doc.getTipoMime();
        if (!"application/pdf".equals(mime) && !"image/jpeg".equals(mime) && !"image/png".equals(mime)) {
            mime = "application/octet-stream";
        }

        String nombreDescarga = doc.getNombreOriginal() != null
                ? doc.getNombreOriginal().replaceAll("[^a-zA-Z0-9._-]", "_")
                : doc.getNombreArchivo();

        response.setContentType(mime);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Disposition", "inline; filename=\"" + nombreDescarga + "\"");
        response.setContentLengthLong(Files.size(archivo));

        Files.copy(archivo, response.getOutputStream());
    }
}
