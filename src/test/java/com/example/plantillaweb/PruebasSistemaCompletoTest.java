package com.example.plantillaweb;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.dao.DocumentoDAO;
import com.example.plantillaweb.dao.EstudianteDAO;
import com.example.plantillaweb.dao.SolicitudMatriculaDAO;
import com.example.plantillaweb.model.DocumentoEstudiante;
import com.example.plantillaweb.model.Estudiante;
import com.example.plantillaweb.model.MatriculaCurso;
import com.example.plantillaweb.model.SolicitudMatricula;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PruebasSistemaCompletoTest {

    private static final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private static final SolicitudMatriculaDAO solicitudDAO = new SolicitudMatriculaDAO();
    private static final DocumentoDAO documentoDAO = new DocumentoDAO();

    private static String testDni = "88" + String.format("%06d", new Random().nextInt(999999));
    private static int estudianteId = 0;
    private static int matriculaId = 0;

    @Test
    @Order(1)
    void prueba01_RegistroNuevoEstudiante() throws SQLException {
        Estudiante e = new Estudiante();
        e.setTipoDocumento("DNI");
        e.setNumeroDocumento(testDni);
        e.setCodigoEstudiante("EST-" + testDni);
        e.setNombres("Carlos");
        e.setApellidoPaterno("Mendoza");
        e.setApellidoMaterno("Alanya");
        e.setFechaNacimiento(LocalDate.of(2004, 5, 15));
        e.setEdad(20);
        e.setSexo("Masculino");
        e.setTelefono("964112233");
        e.setEmail("carlos.mendoza" + testDni + "@gmail.com");
        e.setDireccion("Av. Real 123");
        e.setDistrito("El Tambo");
        e.setProvincia("Huancayo");
        e.setDepartamento("Junín");
        e.setAvatar("carlos.svg");
        e.setApoderadoNombres("Juan Mendoza");
        e.setApoderadoParentesco("Padre");
        e.setApoderadoTelefono("954998877");
        e.setEstado(true);

        int idGenerado = estudianteDAO.guardar(e);
        assertTrue(idGenerado > 0, "El estudiante debe guardarse en SQL Server correctamente con ID > 0");
        estudianteId = idGenerado;
        System.out.println("[PRUEBA 1 EXITOSA] Estudiante guardado en dbo.estudiante con ID: " + estudianteId + ", DNI: " + testDni);
    }

    @Test
    @Order(2)
    void prueba02_ConsultaDirectaEstudiante() throws SQLException {
        assertTrue(estudianteId > 0, "Debe existir estudiante registrado");
        Estudiante e = estudianteDAO.buscarPorId(estudianteId);
        assertNotNull(e, "El estudiante debe existir en la base de datos PlantillaWeb");
        assertEquals(testDni, e.getNumeroDocumento());
        assertEquals("Carlos", e.getNombres());
        assertEquals("Mendoza", e.getApellidoPaterno());
        assertEquals("Alanya", e.getApellidoMaterno());
        System.out.println("[PRUEBA 2 EXITOSA] Consulta directa verificó estudiante: " + e.getNombreCompleto());
    }

    @Test
    @Order(3)
    void prueba03_prueba04_RegistroMatriculaConCursosYDocentes() throws SQLException {
        // Creamos cursos detallados con asignación docente
        List<MatriculaCurso> cursos = new ArrayList<>();

        MatriculaCurso mc1 = new MatriculaCurso();
        mc1.setIdCurso(1);
        mc1.setIdDocente(1);
        mc1.setTipoCursado("Regular");
        mc1.setEstado("Matriculado");
        cursos.add(mc1);

        MatriculaCurso mc2 = new MatriculaCurso();
        mc2.setIdCurso(2);
        mc2.setIdDocente(2);
        mc2.setTipoCursado("Regular");
        mc2.setEstado("Matriculado");
        cursos.add(mc2);

        matriculaId = solicitudDAO.registrarMatriculaAvanzada(
                estudianteId,
                1, // idPrograma
                1, // idPeriodo
                1, // idTurnoPrograma
                "PRIMERA",
                "Auxiliar Técnico",
                "Presencial",
                "Noche",
                1, // Docente principal
                0, // cursosJalados
                "150.00",
                "0.00",
                "Depósito Bancario",
                "OP-" + testDni,
                "Pagado",
                "Matriculada",
                "Matrícula inicial de prueba automatizada",
                "carlos.svg",
                cursos,
                null,
                1 // idUsuarioRegistro
        );

        assertTrue(matriculaId > 0, "La matrícula debe generarse con ID > 0 en dbo.matricula");

        // Comprobamos la relación en dbo.matricula_curso con docentes
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id_curso, id_docente FROM dbo.matricula_curso WHERE id_matricula = ?")) {
            ps.setInt(1, matriculaId);
            try (ResultSet rs = ps.executeQuery()) {
                int totalCursos = 0;
                while (rs.next()) {
                    totalCursos++;
                    assertTrue(rs.getInt("id_docente") > 0, "Cada curso debe tener asignado su docente");
                }
                assertEquals(2, totalCursos, "Se debieron registrar exactamente 2 cursos matriculados");
            }
        }

        System.out.println("[PRUEBA 3 Y 4 EXITOSAS] Matrícula generada (ID=" + matriculaId + ") con cursos y docentes vinculados.");
    }

    @Test
    @Order(5)
    void prueba05_RegistroDocumentosDigitales() throws SQLException {
        DocumentoEstudiante doc = new DocumentoEstudiante();
        doc.setIdEstudiante(estudianteId);
        doc.setIdMatricula(matriculaId);
        doc.setIdRequisito(1);
        doc.setNombreRequisito("DNI Digitalizado");
        doc.setNombreOriginal("dni_carlos.pdf");
        doc.setNombreArchivo("doc_" + testDni + "_dni.pdf");
        doc.setRutaArchivo("uploads/documentos/" + doc.getNombreArchivo());
        doc.setTipoMime("application/pdf");
        doc.setTamanioBytes(102400L);
        doc.setEstado("Aprobado");
        doc.setObservaciones("Documento legible y validado satisfactoriamente");

        int idDoc = documentoDAO.registrarDocumento(doc);
        assertTrue(idDoc > 0, "El documento digital debe guardarse en dbo.documento_estudiante");

        List<DocumentoEstudiante> lista = documentoDAO.listarPorEstudiante(estudianteId);
        assertFalse(lista.isEmpty(), "La lista de documentos del estudiante no debe estar vacía");
        System.out.println("[PRUEBA 5 EXITOSA] Documento digital guardado y verificado con ID: " + idDoc);
    }

    @Test
    @Order(6)
    void prueba06_BusquedaEstudiantePorDniYTermino() throws SQLException {
        Estudiante encontrado = estudianteDAO.buscarPorDni(testDni);
        assertNotNull(encontrado, "Debe encontrar el estudiante por DNI exacto");
        assertEquals("Carlos", encontrado.getNombres());

        List<Estudiante> porNombre = estudianteDAO.buscarPorTermino("Mendoza");
        assertFalse(porNombre.isEmpty(), "Debe encontrar coincidencias por apellido");
        assertTrue(porNombre.stream().anyMatch(e -> e.getNumeroDocumento().equals(testDni)));
        System.out.println("[PRUEBA 6 EXITOSA] Búsqueda por DNI y término exitosa.");
    }

    @Test
    @Order(7)
    void prueba07_ProcesoRatificacionReutilizandoEstudiante() throws SQLException {
        int totalEstudiantesAntes = estudianteDAO.contarEstudiantes();

        // En ratificación se registra una nueva matrícula usando el MISMO estudianteId
        int nuevaMatriculaId = solicitudDAO.registrarMatriculaAvanzada(
                estudianteId,
                1,
                1,
                1,
                "RATIFICACION",
                "Técnico",
                "Presencial",
                "Noche",
                1,
                0,
                "120.00",
                "0.00",
                "Efectivo",
                "OP-RAT-" + testDni,
                "Pagado",
                "Matriculada",
                "Ratificación de matrícula periodo siguiente",
                "carlos.svg",
                null,
                "DES01,DES02",
                1
        );

        assertTrue(nuevaMatriculaId > 0, "La ratificación debe crear una nueva matrícula");
        assertNotEquals(matriculaId, nuevaMatriculaId, "Debe ser una matrícula con id diferente");

        int totalEstudiantesDespues = estudianteDAO.contarEstudiantes();
        assertEquals(totalEstudiantesAntes, totalEstudiantesDespues,
                "El proceso de ratificación NO debe duplicar registros en dbo.estudiante");
        System.out.println("[PRUEBA 7 EXITOSA] Ratificación completada reutilizando estudiante sin duplicar.");
    }

    @Test
    @Order(8)
    void prueba08_RegistroPagoVinculado() throws SQLException {
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(1) FROM dbo.pago WHERE id_matricula = ?")) {
            ps.setInt(1, matriculaId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                int count = rs.getInt(1);
                assertTrue(count > 0, "Debe existir un pago registrado y vinculado a la matrícula");
            }
        }
        System.out.println("[PRUEBA 8 EXITOSA] Pago verificado y vinculado a la matrícula en dbo.pago.");
    }

    @Test
    @Order(10)
    void prueba10_PersistenciaBaseDatos() throws SQLException {
        try (Connection con = Conexion.getConnection()) {
            assertNotNull(con, "Conexión a SQL Server debe estar activa");
            assertEquals("PlantillaWeb", con.getCatalog(), "La base de datos DEBE ser exclusivamente PlantillaWeb");

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT codigo_matricula, estado FROM dbo.matricula WHERE id_matricula = ?")) {
                ps.setInt(1, matriculaId);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("Matriculada", rs.getString("estado"));
                }
            }
        }
        System.out.println("[PRUEBA 10 EXITOSA] Persistencia íntegra comprobada en base de datos PlantillaWeb.");
    }

    @Test
    @Order(11)
    void prueba11_EstadisticasYCambioEstadoDAO() throws SQLException {
        int total = solicitudDAO.contarTotalMatriculas();
        int activas = solicitudDAO.contarMatriculasActivas();
        int pendientes = solicitudDAO.contarMatriculasPendientes();
        BigDecimal monto = solicitudDAO.sumarMontoRecaudado();

        assertTrue(total >= 1, "Debe haber al menos 1 matrícula");
        assertTrue(activas >= 0 && activas <= total);
        assertTrue(pendientes >= 0 && pendientes <= total);
        assertNotNull(monto);
        assertTrue(monto.compareTo(BigDecimal.ZERO) >= 0);

        List<SolicitudMatricula> lista = solicitudDAO.listarMatriculasCompletas();
        for (SolicitudMatricula s : lista) {
            if (s.getMontoPago() != null) {
                assertFalse(s.getMontoPago().startsWith("S/"),
                        "montoPago en DAO no debe incluir prefijo 'S/' para evitar doble prefijo");
            }
        }

        // Probar cambio de estado y restaurar estado original
        assertTrue(solicitudDAO.cambiarEstadoMatricula(matriculaId, "Completada"));
        SolicitudMatricula actualizada = solicitudDAO.obtenerMatriculaPorId(matriculaId);
        assertNotNull(actualizada);
        assertEquals("Completada", actualizada.getEstadoSolicitud());
        assertTrue(solicitudDAO.cambiarEstadoMatricula(matriculaId, "Matriculada"));
    }

    @AfterAll
    static void limpiarRegistrosTemporalesDePrueba() throws SQLException {
        if (estudianteId <= 0) {
            return;
        }
        try (Connection con = Conexion.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE mc FROM dbo.matricula_curso mc INNER JOIN dbo.matricula m ON mc.id_matricula = m.id_matricula WHERE m.id_estudiante = ?")) {
                ps.setInt(1, estudianteId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE p FROM dbo.pago p LEFT JOIN dbo.matricula m ON p.id_matricula = m.id_matricula LEFT JOIN dbo.solicitud_matricula s ON p.id_solicitud = s.id_solicitud WHERE m.id_estudiante = ? OR s.id_estudiante = ?")) {
                ps.setInt(1, estudianteId);
                ps.setInt(2, estudianteId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM dbo.documento_estudiante WHERE id_estudiante = ?")) {
                ps.setInt(1, estudianteId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM dbo.matricula WHERE id_estudiante = ?")) {
                ps.setInt(1, estudianteId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM dbo.solicitud_matricula WHERE id_estudiante = ?")) {
                ps.setInt(1, estudianteId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM dbo.estudiante WHERE id_estudiante = ?")) {
                ps.setInt(1, estudianteId);
                ps.executeUpdate();
            }
        }
    }
}
