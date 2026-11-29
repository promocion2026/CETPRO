package com.example.plantillaweb.filter;

import com.example.plantillaweb.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de control de acceso por rol en AuthFilter.
 */
class AuthFilterTest {

    private Usuario usuarioConRol(String rol) {
        Usuario u = new Usuario();
        u.setNombreRol(rol);
        u.setEstado(true);
        return u;
    }

    @Test
    void administradorTieneAccesoTotal() {
        Usuario admin = usuarioConRol("Administrador");
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/usuarios"));
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/programas"));
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/modulos"));
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/cursos"));
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/periodos"));
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/pagos"));
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/matricula"));
        assertTrue(AuthFilter.tienePermisoRuta(admin, "/reportes"));
    }

    @Test
    void secretariaAccedeAMatriculasEstudiantesDocentesYReportesPeroNoAUsuariosNiPagos() {
        Usuario sec = usuarioConRol("Secretaria");
        assertTrue(AuthFilter.tienePermisoRuta(sec, "/matricula"));
        assertTrue(AuthFilter.tienePermisoRuta(sec, "/personas"));
        assertTrue(AuthFilter.tienePermisoRuta(sec, "/docentes"));
        assertTrue(AuthFilter.tienePermisoRuta(sec, "/academico"));
        assertTrue(AuthFilter.tienePermisoRuta(sec, "/reportes"));

        assertFalse(AuthFilter.tienePermisoRuta(sec, "/usuarios"));
        assertFalse(AuthFilter.tienePermisoRuta(sec, "/pagos"));
        assertFalse(AuthFilter.tienePermisoRuta(sec, "/programas"));
        assertFalse(AuthFilter.tienePermisoRuta(sec, "/cursos"));
    }

    @Test
    void tesoreriaAccedeAPagosYReportesPeroNoAMatriculasNiUsuarios() {
        Usuario tes = usuarioConRol("Tesoreria");
        assertTrue(AuthFilter.tienePermisoRuta(tes, "/pagos"));
        assertTrue(AuthFilter.tienePermisoRuta(tes, "/reportes"));
        assertTrue(AuthFilter.tienePermisoRuta(tes, "/dashboard"));

        assertFalse(AuthFilter.tienePermisoRuta(tes, "/matricula"));
        assertFalse(AuthFilter.tienePermisoRuta(tes, "/usuarios"));
        assertFalse(AuthFilter.tienePermisoRuta(tes, "/docentes"));
    }

    @Test
    void docenteSoloAccedeAOrganizacionAcademicaYPanel() {
        Usuario doc = usuarioConRol("Docente");
        assertTrue(doc.isDocente());
        assertTrue(AuthFilter.tienePermisoRuta(doc, "/academico"));
        assertTrue(AuthFilter.tienePermisoRuta(doc, "/dashboard"));
        assertTrue(AuthFilter.tienePermisoRuta(doc, "/perfil"));

        assertFalse(AuthFilter.tienePermisoRuta(doc, "/usuarios"));
        assertFalse(AuthFilter.tienePermisoRuta(doc, "/pagos"));
        assertFalse(AuthFilter.tienePermisoRuta(doc, "/matricula"));
        assertFalse(AuthFilter.tienePermisoRuta(doc, "/reportes"));
    }

    @Test
    void usuarioSinRolAdministrativoNoAccedeAModulosRestringidos() {
        Usuario est = usuarioConRol("Estudiante");
        assertTrue(AuthFilter.tienePermisoRuta(est, "/dashboard"));
        assertFalse(AuthFilter.tienePermisoRuta(est, "/matricula"));
        assertFalse(AuthFilter.tienePermisoRuta(est, "/pagos"));
        assertFalse(AuthFilter.tienePermisoRuta(est, "/reportes"));
        assertFalse(AuthFilter.tienePermisoRuta(est, "/usuarios"));
        assertFalse(AuthFilter.tienePermisoRuta(null, "/dashboard"));
    }
}
