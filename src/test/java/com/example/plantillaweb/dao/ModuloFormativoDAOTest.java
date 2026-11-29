package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.ModuloFormativo;
import com.example.plantillaweb.model.Programa;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas para ModuloFormativoDAO:
 * - Operaciones CRUD y borrado lógico (cambio de estado).
 * - Detección de duplicados de código y nombre por programa y ciclo.
 * - Validación estricta de ciclo (no asumir equivalencia de 'Ambos').
 * - Verificación de integridad histórica (7 programas, 11 cursos, 5 matrículas).
 * - Limpieza estricta de registros temporales para no dejar módulos ficticios.
 */
class ModuloFormativoDAOTest {

    private final ModuloFormativoDAO moduloDAO = new ModuloFormativoDAO();
    private final ProgramaDAO programaDAO = new ProgramaDAO();

    @Test
    void operacionesCrudYCambioEstadoTemporal() throws Exception {
        List<Programa> programas = programaDAO.listarTodos();
        assertFalse(programas.isEmpty(), "Debe existir al menos un programa en la base de datos");
        int idPrograma = programas.get(0).getIdPrograma();

        String sufijo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String codigoTmp = "MF-" + sufijo;
        String nombreTmp = "Módulo de Prueba " + sufijo;

        ModuloFormativo mf = new ModuloFormativo();
        mf.setIdPrograma(idPrograma);
        mf.setCiclo(ModuloFormativo.CICLO_TECNICO);
        mf.setCodigo(codigoTmp);
        mf.setNombre(nombreTmp);
        mf.setNumeroOrden(1);
        mf.setHorasTotales(300);
        mf.setCreditosTotales(12);
        mf.setEstado(true);

        int idCreado = 0;
        try {
            assertTrue(moduloDAO.guardar(mf), "Debe guardar el módulo formativo");
            idCreado = mf.getIdModuloFormativo();
            assertTrue(idCreado > 0, "El ID generado debe ser mayor a 0");

            ModuloFormativo leido = moduloDAO.obtenerPorId(idCreado);
            assertNotNull(leido);
            assertEquals(codigoTmp, leido.getCodigo());
            assertEquals(nombreTmp, leido.getNombre());
            assertEquals(ModuloFormativo.CICLO_TECNICO, leido.getCiclo());
            assertEquals(300, leido.getHorasTotales());
            assertEquals(12, leido.getCreditosTotales());
            assertTrue(leido.isEstado());

            // Actualización
            leido.setNombre("Módulo Editado " + sufijo);
            leido.setHorasTotales(360);
            leido.setCreditosTotales(15);
            assertTrue(moduloDAO.actualizar(leido), "Debe actualizar el módulo formativo");

            ModuloFormativo actualizado = moduloDAO.obtenerPorId(idCreado);
            assertEquals("Módulo Editado " + sufijo, actualizado.getNombre());
            assertEquals(360, actualizado.getHorasTotales());
            assertEquals(15, actualizado.getCreditosTotales());

            // Desactivación lógica (cambio de estado)
            assertTrue(moduloDAO.cambiarEstado(idCreado, false), "Debe desactivar el módulo");
            ModuloFormativo desactivado = moduloDAO.obtenerPorId(idCreado);
            assertFalse(desactivado.isEstado(), "El estado debe ser inactivo");

            // Reactivación lógica
            assertTrue(moduloDAO.cambiarEstado(idCreado, true), "Debe reactivar el módulo");
            ModuloFormativo reactivado = moduloDAO.obtenerPorId(idCreado);
            assertTrue(reactivado.isEstado(), "El estado debe ser activo nuevamente");

        } finally {
            if (idCreado > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.modulo_formativo WHERE id_modulo_formativo = ?")) {
                    ps.setInt(1, idCreado);
                    ps.executeUpdate();
                }
            }
        }
    }

    @Test
    void previeneDuplicadosYFiltraCicloEstrictamente() throws Exception {
        List<Programa> programas = programaDAO.listarTodos();
        assertFalse(programas.isEmpty());
        int idPrograma = programas.get(0).getIdPrograma();

        String sufijo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String codigoTmp = "MF-" + sufijo;

        ModuloFormativo mf1 = new ModuloFormativo();
        mf1.setIdPrograma(idPrograma);
        mf1.setCiclo(ModuloFormativo.CICLO_AUXILIAR);
        mf1.setCodigo(codigoTmp);
        mf1.setNombre("Módulo Auxiliar " + sufijo);

        int id1 = 0;
        try {
            assertTrue(moduloDAO.guardar(mf1));
            id1 = mf1.getIdModuloFormativo();

            // Debe detectar duplicado en mismo programa y ciclo
            assertTrue(moduloDAO.existeCodigoEnProgramaCiclo(idPrograma, ModuloFormativo.CICLO_AUXILIAR, codigoTmp, 0));
            // Al excluir el mismo registro no debe marcarse como duplicado
            assertFalse(moduloDAO.existeCodigoEnProgramaCiclo(idPrograma, ModuloFormativo.CICLO_AUXILIAR, codigoTmp, id1));

            // No asumir equivalencia de 'Ambos': en ciclo 'Técnico' con mismo código no debe reportarse como duplicado de ciclo auxiliar
            assertFalse(moduloDAO.existeCodigoEnProgramaCiclo(idPrograma, ModuloFormativo.CICLO_TECNICO, codigoTmp, 0));

            // Filtro por ciclo específico debe retornar solo dicho ciclo
            final int idCreado = id1;
            List<ModuloFormativo> listaAux = moduloDAO.listarPorProgramaYCiclo(idPrograma, ModuloFormativo.CICLO_AUXILIAR);
            assertTrue(listaAux.stream().anyMatch(m -> m.getIdModuloFormativo() == idCreado));
            List<ModuloFormativo> listaTec = moduloDAO.listarPorProgramaYCiclo(idPrograma, ModuloFormativo.CICLO_TECNICO);
            assertFalse(listaTec.stream().anyMatch(m -> m.getIdModuloFormativo() == idCreado));

        } finally {
            if (id1 > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.modulo_formativo WHERE id_modulo_formativo = ?")) {
                    ps.setInt(1, id1);
                    ps.executeUpdate();
                }
            }
        }
    }

    @Test
    void verificaIntegridadDeProgramasCursosYMatriculasHistoricas() throws Exception {
        try (Connection con = Conexion.getConnection()) {
            // 7 programas
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.programa");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(7, rs.getInt(1), "Deben conservarse exactamente los 7 programas históricos");
            }

            // 11 cursos
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.curso");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(11, rs.getInt(1), "Deben conservarse exactamente los 11 cursos históricos");
            }

            // Matrículas históricas conservadas (al menos las 5 iniciales)
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM dbo.matricula");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertTrue(rs.getInt(1) >= 5, "Deben conservarse al menos las 5 matrículas históricas iniciales");
            }
        }
    }
}
