package com.example.plantillaweb.service;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servicio centralizado para validar, almacenar y recuperar documentos de matrícula
 * de forma segura fuera del webroot.
 */
public class DocumentoStorageService {

    private static final Logger LOG = Logger.getLogger(DocumentoStorageService.class.getName());

    public static final String ENV_UPLOAD_DIR = "MINETRACK_UPLOAD_DIR";
    public static final long MAX_FILE_SIZE_BYTES = 10L * 1024L * 1024L; // 10 MB

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(".pdf", ".jpg", ".jpeg", ".png");

    private static final Map<String, Set<String>> MIMES_POR_EXTENSION = Map.of(
            ".pdf", Set.of("application/pdf"),
            ".jpg", Set.of("image/jpeg", "image/pjpeg"),
            ".jpeg", Set.of("image/jpeg", "image/pjpeg"),
            ".png", Set.of("image/png")
    );

    private static final Set<String> EXTENSIONES_PELIGROSAS = Set.of(
            "jsp", "jspx", "jspf", "exe", "bat", "cmd", "sh", "bash", "ps1",
            "html", "htm", "xhtml", "js", "mjs", "php", "phtml", "asp", "aspx",
            "dll", "jar", "war", "ear", "class", "vbs", "vbe", "msi", "scr",
            "com", "pif", "svg", "cgi", "pl", "py", "rb"
    );

    private final Path baseDir;

    public DocumentoStorageService() {
        this(resolverDirectorioBase());
    }

    public DocumentoStorageService(Path baseDir) {
        this.baseDir = baseDir.toAbsolutePath().normalize();
    }

    /**
     * Resuelve el directorio de almacenamiento externo al webroot.
     * Prioriza la variable de entorno MINETRACK_UPLOAD_DIR.
     */
    public static Path resolverDirectorioBase() {
        String envDir = System.getenv(ENV_UPLOAD_DIR);
        if (envDir != null && !envDir.isBlank()) {
            return Path.of(envDir.trim()).toAbsolutePath().normalize();
        }
        String userHome = System.getProperty("user.home");
        if (userHome != null && !userHome.isBlank()) {
            return Path.of(userHome, "plantillaweb-uploads", "documentos").toAbsolutePath().normalize();
        }
        return Path.of(System.getProperty("java.io.tmpdir"), "plantillaweb-uploads", "documentos")
                .toAbsolutePath().normalize();
    }

    public Path getBaseDir() {
        return baseDir;
    }

    /**
     * Valida un Part subido desde el formulario antes de iniciar operaciones en BD.
     */
    public ValidatedFile validarPart(Part part) throws DocumentValidationException {
        if (part == null) {
            throw new DocumentValidationException("No se recibió ningún archivo.");
        }
        String nombreOriginal = extraerNombreArchivo(part.getSubmittedFileName());
        long tamanio = part.getSize();
        if (tamanio <= 0) {
            throw new DocumentValidationException("El archivo \"" + nombreOriginal + "\" está vacío o no tiene contenido.");
        }
        if (tamanio > MAX_FILE_SIZE_BYTES) {
            throw new DocumentValidationException(
                    "El archivo \"" + nombreOriginal + "\" supera el tamaño máximo permitido de 10 MB.");
        }

        byte[] contenido;
        try (InputStream is = part.getInputStream()) {
            contenido = leerConLimite(is, MAX_FILE_SIZE_BYTES);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Error leyendo flujo del archivo subido", e);
            throw new DocumentValidationException("No se pudo leer el archivo \"" + nombreOriginal + "\".");
        }

        return validarContenido(nombreOriginal, part.getContentType(), contenido);
    }

    /**
     * Valida nombre, extensión (lista blanca y rechazo de doble extensión),
     * tipo MIME, tamaño y firma mágica (magic bytes) del archivo.
     */
    public ValidatedFile validarContenido(String nombreArchivo, String contentType, byte[] contenido)
            throws DocumentValidationException {
        String nombreLimpio = extraerNombreArchivo(nombreArchivo);

        if (contenido == null || contenido.length == 0) {
            throw new DocumentValidationException("El archivo \"" + nombreLimpio + "\" está vacío.");
        }
        if (contenido.length > MAX_FILE_SIZE_BYTES) {
            throw new DocumentValidationException(
                    "El archivo \"" + nombreLimpio + "\" supera el tamaño máximo permitido de 10 MB.");
        }

        String extension = validarNombreYExtension(nombreLimpio);
        String mimeNormalizado = validarMime(contentType, extension, nombreLimpio);
        validarFirmaReal(contenido, extension, nombreLimpio);

        return new ValidatedFile(nombreLimpio, extension, mimeNormalizado, contenido);
    }

    /**
     * Guarda en disco un archivo previamente validado usando un nombre aleatorio UUID,
     * sin sobrescribir archivos existentes y garantizando que permanezca dentro de baseDir.
     */
    public StoredFile guardar(ValidatedFile archivoValidado) throws IOException {
        Files.createDirectories(baseDir);

        String extensionCanonica = ".jpeg".equals(archivoValidado.extension()) ? ".jpg" : archivoValidado.extension();
        String nombreSeguro = "DOC_" + UUID.randomUUID().toString().replace("-", "") + extensionCanonica;

        Path destino = baseDir.resolve(nombreSeguro).normalize();
        if (!destino.startsWith(baseDir)) {
            throw new SecurityException("Intento de traversal de directorio detectado.");
        }

        try (var os = Files.newOutputStream(destino, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            os.write(archivoValidado.contenido());
        }

        return new StoredFile(
                archivoValidado.nombreOriginal(),
                nombreSeguro,
                destino.toAbsolutePath().toString(),
                archivoValidado.mimeType(),
                archivoValidado.contenido().length
        );
    }

    /**
     * Resuelve de forma segura la ruta de un documento almacenado para su lectura controlada.
     * Devuelve null si el nombre es inválido, intenta traversal o el archivo no existe.
     */
    public Path resolverArchivoSeguro(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return null;
        }
        if (nombreArchivo.contains("..") || nombreArchivo.contains("/") || nombreArchivo.contains("\\")
                || nombreArchivo.indexOf('\0') >= 0) {
            return null;
        }
        Path ruta = baseDir.resolve(nombreArchivo).normalize();
        if (!ruta.startsWith(baseDir) || !Files.isRegularFile(ruta)) {
            return null;
        }
        return ruta;
    }

    /**
     * Elimina un archivo guardado previamente (usado para rollback si falla la BD).
     */
    public void eliminarSilencioso(String nombreArchivo) {
        try {
            Path ruta = resolverArchivoSeguro(nombreArchivo);
            if (ruta != null) {
                Files.deleteIfExists(ruta);
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudo limpiar archivo temporal tras rollback: {0}", e.getMessage());
        }
    }

    private String extraerNombreArchivo(String rawName) throws DocumentValidationException {
        if (rawName == null || rawName.isBlank()) {
            throw new DocumentValidationException("El nombre del archivo es obligatorio.");
        }
        if (rawName.indexOf('\0') >= 0) {
            throw new DocumentValidationException("Nombre de archivo inválido.");
        }
        String sinRuta = rawName.replace('\\', '/');
        int idx = sinRuta.lastIndexOf('/');
        String soloNombre = (idx >= 0) ? sinRuta.substring(idx + 1) : sinRuta;
        soloNombre = soloNombre.trim();
        if (soloNombre.isEmpty() || soloNombre.contains("..")) {
            throw new DocumentValidationException("Nombre de archivo inválido.");
        }
        return soloNombre;
    }

    private String validarNombreYExtension(String nombreArchivo) throws DocumentValidationException {
        int ultimoPunto = nombreArchivo.lastIndexOf('.');
        if (ultimoPunto <= 0 || ultimoPunto == nombreArchivo.length() - 1) {
            throw new DocumentValidationException(
                    "El archivo \"" + nombreArchivo + "\" debe tener una extensión válida (.pdf, .jpg, .jpeg, .png).");
        }

        String extension = nombreArchivo.substring(ultimoPunto).toLowerCase(Locale.ROOT);
        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new DocumentValidationException(
                    "Formato no permitido para \"" + nombreArchivo + "\". Solo se aceptan archivos PDF, JPG, JPEG o PNG.");
        }

        // Rechazar extensiones dobles engañosas (ej. documento.jsp.pdf, payload.exe.jpg, doc.pdf.jsp)
        String[] segmentos = nombreArchivo.split("\\.");
        if (segmentos.length > 2) {
            for (int i = 1; i < segmentos.length - 1; i++) {
                String seg = segmentos[i].toLowerCase(Locale.ROOT).trim();
                if (EXTENSIONES_PELIGROSAS.contains(seg)) {
                    throw new DocumentValidationException(
                            "Nombre de archivo rechazado por doble extensión sospechosa: \"" + nombreArchivo + "\".");
                }
            }
        }

        return extension;
    }

    private String validarMime(String contentType, String extension, String nombreArchivo)
            throws DocumentValidationException {
        if (contentType == null || contentType.isBlank()) {
            throw new DocumentValidationException(
                    "No se pudo verificar el tipo MIME del archivo \"" + nombreArchivo + "\".");
        }
        String mimeLimpio = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
        Set<String> permitidos = MIMES_POR_EXTENSION.get(extension);
        if (permitidos == null || !permitidos.contains(mimeLimpio)) {
            throw new DocumentValidationException(
                    "El tipo MIME (" + mimeLimpio + ") no corresponde a un archivo " + extension + " válido.");
        }
        return "image/pjpeg".equals(mimeLimpio) ? "image/jpeg" : mimeLimpio;
    }

    private void validarFirmaReal(byte[] contenido, String extension, String nombreArchivo)
            throws DocumentValidationException {
        boolean firmaValida = switch (extension) {
            case ".pdf" -> esPdf(contenido);
            case ".jpg", ".jpeg" -> esJpeg(contenido);
            case ".png" -> esPng(contenido);
            default -> false;
        };

        if (!firmaValida) {
            throw new DocumentValidationException(
                    "El contenido real del archivo \"" + nombreArchivo + "\" no coincide con el formato " + extension + ".");
        }
    }

    private static boolean esPdf(byte[] b) {
        return b.length >= 5
                && b[0] == 0x25 // %
                && b[1] == 0x50 // P
                && b[2] == 0x44 // D
                && b[3] == 0x46 // F
                && b[4] == 0x2D; // -
    }

    private static boolean esJpeg(byte[] b) {
        return b.length >= 3
                && (b[0] & 0xFF) == 0xFF
                && (b[1] & 0xFF) == 0xD8
                && (b[2] & 0xFF) == 0xFF;
    }

    private static boolean esPng(byte[] b) {
        byte[] firmaPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        return b.length >= firmaPng.length && Arrays.equals(b, 0, firmaPng.length, firmaPng, 0, firmaPng.length);
    }

    private static byte[] leerConLimite(InputStream is, long maxBytes) throws IOException, DocumentValidationException {
        byte[] buffer = new byte[8192];
        long total = 0;
        var out = new java.io.ByteArrayOutputStream();
        int leidos;
        while ((leidos = is.read(buffer)) != -1) {
            total += leidos;
            if (total > maxBytes) {
                throw new DocumentValidationException(
                        "El archivo supera el tamaño máximo permitido de 10 MB.");
            }
            out.write(buffer, 0, leidos);
        }
        return out.toByteArray();
    }

    public record ValidatedFile(String nombreOriginal, String extension, String mimeType, byte[] contenido) {
    }

    public record StoredFile(String nombreOriginal, String nombreGuardado, String rutaCompleta,
                             String mimeType, long tamanioBytes) {
    }

    public static class DocumentValidationException extends Exception {
        public DocumentValidationException(String message) {
            super(message);
        }
    }
}
