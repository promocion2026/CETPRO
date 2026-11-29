package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Docente;
import com.example.plantillaweb.model.Pago;
import com.example.plantillaweb.model.PeriodoAcademico;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración con SQL Server para Períodos, Pagos, Docentes y Auditoría.
 * Limpia únicamente los registros temporales creados en cada prueba.
 */
class IntegracionModulosDAOTest {

    private final PeriodoDAO periodoDAO = new PeriodoDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final DocenteDAO docenteDAO = new DocenteDAO();
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAO();

    @Test
    void periodoCrudYValidacionCodigo() throws SQLException {
        String cod = "TEST-" + (System.currentTimeMillis() % 100000);
        PeriodoAcademico p = new PeriodoAcademico();
        p.setCodigo(cod);
        p.setNombre("Período de Prueba");
        p.setAnioAcademico(2026);
        p.setFechaInicio(LocalDate.of(2026, 3, 1));
        p.setFechaFin(LocalDate.of(2026, 7, 31));
        p.setEstado(false);

        int id = 0;
        try {
            id = periodoDAO.insertarPeriodo(p);
            assertTrue(id > 0);
            assertTrue(periodoDAO.existeCodigo(cod, 0));
            assertFalse(periodoDAO.existeCodigo(cod, id));

            p.setNombre("Período Actualizado");
            assertTrue(periodoDAO.actualizarPeriodo(p));
            assertTrue(periodoDAO.cambiarEstadoPeriodo(id, true));

            PeriodoAcademico obtenido = periodoDAO.obtenerPeriodoPorId(id);
            assertNotNull(obtenido);
            assertEquals("Período Actualizado", obtenido.getNombre());
            assertTrue(obtenido.isEstado());
        } finally {
            if (id > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.periodo_academico WHERE id_periodo = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
            }
        }
    }

    @Test
    void pagoConsultasRealesEInsercionTemporal() throws SQLException {
        BigDecimal totalConf = pagoDAO.totalConfirmado();
        BigDecimal totalPend = pagoDAO.totalPendiente();
        int totalTodos = pagoDAO.contarTodos();
        assertNotNull(totalConf);
        assertNotNull(totalPend);
        assertTrue(totalTodos >= 0);

        Integer idSolicitudExistente = null;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT TOP 1 id_solicitud FROM dbo.solicitud_matricula ORDER BY id_solicitud ASC");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                idSolicitudExistente = rs.getInt(1);
            }
        }
        if (idSolicitudExistente == null) {
            return;
        }

        int idPago = 0;
        try {
            Pago pago = new Pago();
            pago.setCodigoPago("PAG-TEST-" + (System.currentTimeMillis() % 100000));
            pago.setIdSolicitud(idSolicitudExistente);
            pago.setConcepto("Pago prueba integración");
            pago.setMonto(new BigDecimal("50.00"));
            pago.setFechaPago(LocalDate.now());
            pago.setMedioPago("Efectivo en Caja");
            pago.setEstado("Pagado");
            pago.setIdUsuarioValido(1);

            idPago = pagoDAO.insertarPagoReal(pago);
            assertTrue(idPago > 0);

            Pago guardado = pagoDAO.obtenerPorId(idPago);
            assertNotNull(guardado);
            assertEquals(0, new BigDecimal("50.00").compareTo(guardado.getMonto()));
            assertEquals("Pagado", guardado.getEstado());

            pagoDAO.validarPago(idPago, "Anulado", "Prueba de anulación", 1);
            Pago anulado = pagoDAO.obtenerPorId(idPago);
            assertEquals("Anulado", anulado.getEstado());
        } finally {
            if (idPago > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.pago WHERE id_pago = ?")) {
                    ps.setInt(1, idPago);
                    ps.executeUpdate();
                }
            }
        }
    }

    @Test
    void docenteActivacionYDesactivacionLogica() throws SQLException {
        String dni = "7" + String.format("%07d", (int) (System.currentTimeMillis() % 10000000));
        Docente d = new Docente();
        d.setNombre("Docente");
        d.setApellido("Prueba");
        d.setDni(dni);
        d.setEspecialidad("Informática");
        d.setTelefono("999000111");

        try {
            docenteDAO.insertar(d);
            assertTrue(d.getIdDocente() > 0);

            docenteDAO.cambiarEstado(d.getIdDocente(), false);
            Docente desactivado = docenteDAO.obtenerPorId(d.getIdDocente());
            assertNotNull(desactivado);
            assertFalse(desactivado.isEstado());

            // Debe seguir apareciendo en la administración para poder reactivarse
            List<Docente> listaAdmin = docenteDAO.listar(dni, 1, 50);
            assertTrue(listaAdmin.stream().anyMatch(x -> x.getIdDocente() == d.getIdDocente()));

            docenteDAO.cambiarEstado(d.getIdDocente(), true);
            assertTrue(docenteDAO.obtenerPorId(d.getIdDocente()).isEstado());
        } finally {
            if (d.getIdDocente() > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.docente WHERE id_docente = ?")) {
                    ps.setInt(1, d.getIdDocente());
                    ps.executeUpdate();
                }
            }
        }
    }

    @Test
    void auditoriaRegistraEnBaseDatos() throws SQLException {
        String detalle = "AUDIT-TEST-" + System.currentTimeMillis();
        auditoriaDAO.registrar("sistema", "TEST", null, detalle, 1, "127.0.0.1");

        try (Connection con = Conexion.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(1) FROM dbo.auditoria WHERE detalle = ?")) {
                ps.setString(1, detalle);
                try (ResultSet rs = ps.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(1, rs.getInt(1));
                }
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.auditoria WHERE detalle = ?")) {
                ps.setString(1, detalle);
                ps.executeUpdate();
            }
        }
    }
}
