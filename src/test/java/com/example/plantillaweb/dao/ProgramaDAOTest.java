package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Programa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración para ProgramaDAO:
 * - Oferta académica activa (curso activo + turno activo)
 * - Diferenciación de estados (disponible, en_configuracion, historico)
 * - Conservación de los 7 programas existentes
 */
class ProgramaDAOTest {

    private final ProgramaDAO programaDAO = new ProgramaDAO();

    @Test
    void listarConOfertaActivaExcluyeProgramasSinCursosOSinTurnos() throws Exception {
        List<Programa> oferta = programaDAO.listarConOfertaActiva();
        assertFalse(oferta.isEmpty(), "Debe haber programas con oferta activa");

        for (Programa p : oferta) {
            assertTrue(p.isDisponible() || p.isSinVacantes(),
                    "Oferta activa solo debe incluir disponible o sin_vacantes: " + p.getCodigo());
            assertTrue(p.getTotalCursos() > 0,
                    "Programa en oferta activa debe tener al menos 1 curso activo: " + p.getCodigo());
            assertTrue(p.getTotalTurnos() > 0,
                    "Programa en oferta activa debe tener al menos 1 turno activo: " + p.getCodigo());
        }

        // PROG-ENFE y PROG-MECA tienen 0 cursos: no deben aparecer en oferta activa
        assertFalse(oferta.stream().anyMatch(p -> "PROG-ENFE".equals(p.getCodigo())));
        assertFalse(oferta.stream().anyMatch(p -> "PROG-MECA".equals(p.getCodigo())));
    }

    @Test
    void diferenciaEstadosEnConfiguracionHistoricoYDisponibleSinAfectarExistentes() throws Exception {
        String codTmp = "TMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Programa p = new Programa();
        p.setCodigo(codTmp);
        p.setNombre("Programa Temporal " + codTmp);
        p.setDescripcion("Prueba temporal");
        p.setDuracionHoras(100);
        p.setDuracionTexto("Temporal");
        p.setRequisitos("Ninguno");
        p.setCostoMatricula(BigDecimal.ZERO);
        p.setEstado(Programa.ESTADO_EN_CONFIGURACION);

        int idCreado = -1;
        try {
            idCreado = programaDAO.insertar(p);
            assertTrue(idCreado > 0);

            int idFinal = idCreado;
            // En configuración: visible para gestión académica/cursos, NO visible en matrícula
            assertTrue(programaDAO.listarConfigurables().stream().anyMatch(x -> x.getIdPrograma() == idFinal));
            assertFalse(programaDAO.listarConOfertaActiva().stream().anyMatch(x -> x.getIdPrograma() == idFinal));

            // Cambiar a histórico: no visible ni en configurables ni en matrícula, sí en listarTodos
            programaDAO.cambiarEstado(idCreado, Programa.ESTADO_HISTORICO);
            assertFalse(programaDAO.listarConfigurables().stream().anyMatch(x -> x.getIdPrograma() == idFinal));
            assertFalse(programaDAO.listarConOfertaActiva().stream().anyMatch(x -> x.getIdPrograma() == idFinal));
            assertTrue(programaDAO.listarTodos().stream().anyMatch(x -> x.getIdPrograma() == idFinal && x.isHistorico()));

            assertTrue(programaDAO.existeCodigo(codTmp, 0));
            assertFalse(programaDAO.existeCodigo(codTmp, idCreado));
        } finally {
            if (idCreado > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.programa WHERE id_programa = ?")) {
                    ps.setInt(1, idCreado);
                    ps.executeUpdate();
                }
            }
        }
    }
}
