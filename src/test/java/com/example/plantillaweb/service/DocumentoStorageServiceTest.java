package com.example.plantillaweb.service;

import com.example.plantillaweb.service.DocumentoStorageService.DocumentValidationException;
import com.example.plantillaweb.service.DocumentoStorageService.StoredFile;
import com.example.plantillaweb.service.DocumentoStorageService.ValidatedFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DocumentoStorageServiceTest {

    @TempDir
    Path tempUploadDir;

    private static byte[] pdfValido() {
        return "%PDF-1.4\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF".getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] jpgValido() {
        return new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10, 0x4A, 0x46};
    }

    private static byte[] pngValido() {
        return new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D};
    }

    @Test
    void aceptaYGuardaPdfValido() throws Exception {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);
        ValidatedFile validado = service.validarContenido("dni_estudiante.pdf", "application/pdf", pdfValido());
        StoredFile guardado = service.guardar(validado);

        assertEquals("dni_estudiante.pdf", guardado.nombreOriginal());
        assertTrue(guardado.nombreGuardado().startsWith("DOC_"));
        assertTrue(guardado.nombreGuardado().endsWith(".pdf"));
        assertNotEquals("dni_estudiante.pdf", guardado.nombreGuardado());
        assertTrue(Files.isRegularFile(Path.of(guardado.rutaCompleta())));
    }

    @Test
    void aceptaYGuardaJpgValido() throws Exception {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);
        ValidatedFile validado = service.validarContenido("foto_carnet.jpg", "image/jpeg", jpgValido());
        StoredFile guardado = service.guardar(validado);

        assertEquals("image/jpeg", guardado.mimeType());
        assertTrue(guardado.nombreGuardado().endsWith(".jpg"));
        assertTrue(Files.isRegularFile(Path.of(guardado.rutaCompleta())));
    }

    @Test
    void aceptaYGuardaPngValido() throws Exception {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);
        ValidatedFile validado = service.validarContenido("constancia.png", "image/png", pngValido());
        StoredFile guardado = service.guardar(validado);

        assertEquals("image/png", guardado.mimeType());
        assertTrue(guardado.nombreGuardado().endsWith(".png"));
        assertTrue(Files.isRegularFile(Path.of(guardado.rutaCompleta())));
    }

    @Test
    void rechazaArchivoJsp() {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);
        byte[] payloadJsp = "<% Runtime.getRuntime().exec(\"calc\"); %>".getBytes(StandardCharsets.UTF_8);

        assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("shell.jsp", "text/plain", payloadJsp));
    }

    @Test
    void rechazaArchivoExeInclusoRenombradoAPdf() {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);
        byte[] payloadExe = new byte[]{0x4D, 0x5A, (byte) 0x90, 0x00, 0x03, 0x00}; // MZ header

        assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("programa.exe", "application/octet-stream", payloadExe));
        assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("disfrazado.pdf", "application/pdf", payloadExe));
    }

    @Test
    void rechazaDobleExtensionEnganosa() {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);

        assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("documento.pdf.jsp", "application/pdf", pdfValido()));
        assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("shell.jsp.pdf", "application/pdf", pdfValido()));
        assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("malware.exe.png", "image/png", pngValido()));
    }

    @Test
    void rechazaArchivoQueSuperaElTamanoMaximo() {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);
        byte[] demasiadoGrande = new byte[(int) DocumentoStorageService.MAX_FILE_SIZE_BYTES + 1];
        System.arraycopy(pdfValido(), 0, demasiadoGrande, 0, 8);

        DocumentValidationException ex = assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("gigante.pdf", "application/pdf", demasiadoGrande));
        assertTrue(ex.getMessage().contains("10 MB"));
    }

    @Test
    void rechazaArchivoVacio() {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);

        assertThrows(DocumentValidationException.class,
                () -> service.validarContenido("vacio.pdf", "application/pdf", new byte[0]));
    }

    @Test
    void persisteEntreReiniciosDeServicioYNoSobrescribe() throws Exception {
        DocumentoStorageService primeraInstancia = new DocumentoStorageService(tempUploadDir);
        StoredFile primero = primeraInstancia.guardar(
                primeraInstancia.validarContenido("dni.pdf", "application/pdf", pdfValido()));
        StoredFile segundo = primeraInstancia.guardar(
                primeraInstancia.validarContenido("dni.pdf", "application/pdf", pdfValido()));

        assertNotEquals(primero.nombreGuardado(), segundo.nombreGuardado());

        // Simular reinicio/redespliegue creando una nueva instancia apuntando al mismo directorio externo
        DocumentoStorageService trasReinicio = new DocumentoStorageService(tempUploadDir);
        Path recuperado = trasReinicio.resolverArchivoSeguro(primero.nombreGuardado());
        assertNotNull(recuperado);
        assertArrayEquals(pdfValido(), Files.readAllBytes(recuperado));
    }

    @Test
    void accesoControladoBloqueaPathTraversal() throws IOException {
        DocumentoStorageService service = new DocumentoStorageService(tempUploadDir);
        Path archivoExterno = tempUploadDir.getParent().resolve("secreto.txt");
        Files.writeString(archivoExterno, "confidencial");

        assertNull(service.resolverArchivoSeguro("../secreto.txt"));
        assertNull(service.resolverArchivoSeguro("..\\secreto.txt"));
        assertNull(service.resolverArchivoSeguro("/etc/passwd"));
        assertNull(service.resolverArchivoSeguro("doc\0.pdf"));
        assertNull(service.resolverArchivoSeguro("no_existe.pdf"));
    }
}
