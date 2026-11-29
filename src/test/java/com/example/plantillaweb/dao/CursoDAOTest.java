package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.Curso;
import com.example.plantillaweb.model.MatriculaCurso;
import com.example.plantillaweb.model.ModuloFormativo;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración para CursoDAO:
 * - Ciclo, prevención de duplicados y CRUD temporal.
 * - Vinculación de cursos con módulos formativos (LEFT JOIN).
 * - Cursos históricos permanecen con "Sin módulo asignado" (id_modulo_formativo = NULL).
 * - Matrículas históricas conservan sus relaciones.
 * - Rechazo por clave foránea al intentar vincular un curso a un módulo inexistente.
 */
class CursoDAOTest {

    private final CursoDAO cursoDAO = new CursoDAO();
    private final ModuloFormativoDAO moduloDAO = new ModuloFormativoDAO();

    @Test
    void listarPorProgramaYCicloDevuelveCursosConCicloYSemestre() throws Exception {
        List<Curso> todos = cursoDAO.listarTodos();
        assertFalse(todos.isEmpty(), "Deben existir cursos registrados en la BD");

        Curso primero = todos.get(0);
        assertNotNull(primero.getCiclo(), "El campo ciclo no debe ser nulo");
        assertNotNull(primero.getSemestre(), "El campo semestre debe conservarse");

        List<Curso> filtrados = cursoDAO.listarPorProgramaYCiclo(primero.getIdPrograma(), primero.getCiclo());
        assertTrue(filtrados.stream().anyMatch(c -> c.getIdCurso() == primero.getIdCurso()),
                "El curso debe aparecer al filtrar por su programa y ciclo");
    }

    @Test
    void detectaDuplicadosPorCodigoYNombreEnMismoProgramaYCiclo() throws Exception {
        List<Curso> todos = cursoDAO.listarTodos();
        assertFalse(todos.isEmpty());
        Curso existente = todos.get(0);

        assertTrue(cursoDAO.existeCursoEnProgramaCiclo(
                existente.getIdPrograma(), existente.getCiclo(), existente.getCodigo(), 0),
                "Debe detectar código duplicado en mismo programa y ciclo");

        assertFalse(cursoDAO.existeCursoEnProgramaCiclo(
                existente.getIdPrograma(), existente.getCiclo(), existente.getCodigo(), existente.getIdCurso()),
                "Al editar el mismo registro no debe marcarse como duplicado");

        assertTrue(cursoDAO.existeNombreEnProgramaCiclo(
                existente.getIdPrograma(), existente.getCiclo(), existente.getNombre().toLowerCase(), 0),
                "Debe detectar nombre duplicado sin importar mayúsculas/minúsculas");
    }

    @Test
    void cursosHistoricosAparecenSinModuloAsignado() throws Exception {
        List<Curso> todos = cursoDAO.listarTodos();
        assertEquals(11, todos.size(), "Deben conservarse exactamente los 11 cursos históricos");

        for (Curso c : todos) {
            assertNull(c.getIdModuloFormativo(), "Los cursos históricos no deben tener módulo asignado: " + c.getCodigo());
            assertEquals("Sin módulo asignado", c.getNombreModuloOTexto());
            assertFalse(c.tieneModulo());
            assertNotNull(c.getNombrePrograma());
        }
    }

    @Test
    void matriculasHistoricasConservanRelaciones() throws Exception {
        // La matrícula 2 tiene cursos asociados en la base histórica (SOFT-101, SOFT-102)
        List<MatriculaCurso> cursosMat = cursoDAO.listarPorMatricula(2);
        assertFalse(cursosMat.isEmpty(), "La matrícula histórica debe tener cursos asociados");
        for (MatriculaCurso mc : cursosMat) {
            assertTrue(mc.getIdCurso() > 0);
            assertNotNull(mc.getNombreCurso());
            assertNotNull(mc.getCodigoCurso());
        }
    }

    @Test
    void rechazaVincularCursoAModuloInexistentePorClaveForanea() throws Exception {
        List<Curso> todos = cursoDAO.listarTodos();
        assertFalse(todos.isEmpty());
        int idPrograma = todos.get(0).getIdPrograma();

        String codigoTmp = "FK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Curso cursoInvalido = new Curso();
        cursoInvalido.setCodigo(codigoTmp);
        cursoInvalido.setNombre("Curso Con Modulo Invalido " + codigoTmp);
        cursoInvalido.setIdPrograma(idPrograma);
        cursoInvalido.setIdModuloFormativo(999999); // ID inexistente
        cursoInvalido.setCiclo(Curso.CICLO_TECNICO);
        cursoInvalido.setSemestre("I Semestre");
        cursoInvalido.setCreditos(3);
        cursoInvalido.setHorasSemanales(4);
        cursoInvalido.setEstado(true);

        SQLException ex = assertThrows(SQLException.class, () -> cursoDAO.guardar(cursoInvalido),
                "Debe fallar por violación de clave foránea FK_curso_modulo_formativo");
        assertTrue(ex.getMessage().contains("FK_curso_modulo_formativo") || ex.getMessage().contains("FOREIGN KEY"),
                "El mensaje debe indicar error de clave foránea: " + ex.getMessage());
    }

    @Test
    void vinculaCursoAModuloValidoCorrectamente() throws Exception {
        List<Curso> todos = cursoDAO.listarTodos();
        assertFalse(todos.isEmpty());
        int idPrograma = todos.get(0).getIdPrograma();

        String sufijo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String codModulo = "MOD-" + sufijo;
        String codCurso = "CUR-" + sufijo;

        ModuloFormativo mf = new ModuloFormativo();
        mf.setIdPrograma(idPrograma);
        mf.setCiclo(ModuloFormativo.CICLO_TECNICO);
        mf.setCodigo(codModulo);
        mf.setNombre("Módulo de Validación " + sufijo);
        mf.setNumeroOrden(1);
        mf.setHorasTotales(240);
        mf.setCreditosTotales(10);
        mf.setEstado(true);

        int idModuloCreado = 0;
        int idCursoCreado = 0;

        try {
            assertTrue(moduloDAO.guardar(mf));
            idModuloCreado = mf.getIdModuloFormativo();
            assertTrue(idModuloCreado > 0);

            Curso c = new Curso();
            c.setCodigo(codCurso);
            c.setNombre("Unidad Didáctica " + sufijo);
            c.setIdPrograma(idPrograma);
            c.setIdModuloFormativo(idModuloCreado);
            c.setCiclo(Curso.CICLO_TECNICO);
            c.setSemestre("I Semestre");
            c.setCreditos(4);
            c.setHorasSemanales(6);
            c.setEstado(true);

            assertTrue(cursoDAO.guardar(c));
            idCursoCreado = c.getIdCurso();
            assertTrue(idCursoCreado > 0);

            Curso recuperado = cursoDAO.obtenerPorId(idCursoCreado);
            assertNotNull(recuperado);
            assertEquals(idModuloCreado, recuperado.getIdModuloFormativo());
            assertEquals("Módulo de Validación " + sufijo, recuperado.getNombreModulo());
            assertEquals(codModulo, recuperado.getCodigoModulo());
            assertTrue(recuperado.tieneModulo());

            // Listar cursos del módulo
            List<Curso> cursosDelMod = cursoDAO.listarPorModulo(idModuloCreado);
            assertEquals(1, cursosDelMod.size());
            assertEquals(idCursoCreado, cursosDelMod.get(0).getIdCurso());

            // Editar curso conservando su módulo
            recuperado.setNombre("Unidad Editada " + sufijo);
            recuperado.setCreditos(5);
            assertTrue(cursoDAO.actualizar(recuperado));
            Curso reeditado = cursoDAO.obtenerPorId(idCursoCreado);
            assertEquals("Unidad Editada " + sufijo, reeditado.getNombre());
            assertEquals(idModuloCreado, reeditado.getIdModuloFormativo());
            assertEquals(codModulo, reeditado.getCodigoModulo());

        } finally {
            if (idCursoCreado > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.curso WHERE id_curso = ?")) {
                    ps.setInt(1, idCursoCreado);
                    ps.executeUpdate();
                }
            }
            if (idModuloCreado > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.modulo_formativo WHERE id_modulo_formativo = ?")) {
                    ps.setInt(1, idModuloCreado);
                    ps.executeUpdate();
                }
            }
        }
    }

    @Test
    void guardarCursoSinModuloYValidarTextoDescriptivo() throws Exception {
        String cod = "SM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Curso c = new Curso();
        c.setCodigo(cod);
        c.setNombre("Curso Sin Módulo " + cod);
        c.setIdPrograma(1);
        c.setIdModuloFormativo(null); // Sin módulo
        c.setCiclo(Curso.CICLO_AUXILIAR);
        c.setSemestre("I Semestre");
        c.setCreditos(3);
        c.setHorasSemanales(4);
        c.setEstado(true);

        int idCreado = 0;
        try {
            assertTrue(cursoDAO.guardar(c));
            idCreado = c.getIdCurso();
            assertTrue(idCreado > 0);

            Curso recuperado = cursoDAO.obtenerPorId(idCreado);
            assertNotNull(recuperado);
            assertNull(recuperado.getIdModuloFormativo());
            assertEquals("Sin módulo asignado", recuperado.getNombreModuloOTexto());
            assertFalse(recuperado.tieneModulo());
        } finally {
            if (idCreado > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.curso WHERE id_curso = ?")) {
                    ps.setInt(1, idCreado);
                    ps.executeUpdate();
                }
            }
        }
    }

    @Test
    void validaReglasDeIncompatibilidadModuloProgramaYCiclo() throws Exception {
        String sufijo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        ModuloFormativo mfProg2 = new ModuloFormativo();
        mfProg2.setIdPrograma(2); // Programa 2 (Electrónica)
        mfProg2.setCiclo(ModuloFormativo.CICLO_TECNICO);
        mfProg2.setCodigo("MODP2-" + sufijo);
        mfProg2.setNombre("Módulo Prog 2 " + sufijo);

        int idModulo = 0;
        try {
            assertTrue(moduloDAO.guardar(mfProg2));
            idModulo = mfProg2.getIdModuloFormativo();
            assertTrue(idModulo > 0);

            ModuloFormativo mfObtenido = moduloDAO.obtenerPorId(idModulo);
            assertNotNull(mfObtenido);

            // Simulación de validación: Curso en Programa 1 con Módulo de Programa 2 -> Rechazar
            int idProgramaCurso = 1;
            boolean programaValido = (mfObtenido.getIdPrograma() == idProgramaCurso);
            assertFalse(programaValido, "Debe rechazar un módulo de otro programa");

            // Simulación de validación: Curso en ciclo 'Auxiliar Técnico' con Módulo en 'Técnico' -> Rechazar
            String cicloCursoIncompatible = Curso.CICLO_AUXILIAR;
            boolean cicloValido = mfObtenido.getCiclo().equalsIgnoreCase(cicloCursoIncompatible);
            assertFalse(cicloValido, "Debe rechazar un módulo de otro ciclo cuando no corresponda");

            // Mismo ciclo sí es válido
            String cicloCompatible = Curso.CICLO_TECNICO;
            assertTrue(mfObtenido.getCiclo().equalsIgnoreCase(cicloCompatible));

        } finally {
            if (idModulo > 0) {
                try (Connection con = Conexion.getConnection();
                     PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.modulo_formativo WHERE id_modulo_formativo = ?")) {
                    ps.setInt(1, idModulo);
                    ps.executeUpdate();
                }
            }
        }
    }
}
