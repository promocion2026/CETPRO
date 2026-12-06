package com.example.plantillaweb.filter;

import com.example.plantillaweb.model.Usuario;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Guardián de acceso: pasa por aquí TODA petición ("/*").
 * - Sin sesión → a /login (excepto rutas públicas).
 * - Rutas admin solo para Administrador.
 * - Rutas de tesorería solo para Tesorería y Administrador.
 * Evita caché de páginas privadas.
 */
@WebFilter("/*")
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        String contexto = request.getContextPath();
        String ruta = request.getRequestURI().substring(contexto.length());

        if (ruta.startsWith("/assets/")) {
            response.setHeader("Cache-Control", "public, max-age=86400");
        } else {
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Expires", "0");
        }

        if (esRutaPublica(ruta)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession();
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            response.sendRedirect(contexto + "/login");
            return;
        }

        // Control de acceso por rol
        if (!tienePermisoRuta(usuario, ruta)) {
            Flash.error(request, mensajeAccesoDenegado(ruta));
            response.sendRedirect(contexto + "/dashboard");
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * Evalúa si un usuario autenticado tiene permiso para acceder a la ruta solicitada.
     */
    public static boolean tienePermisoRuta(Usuario usuario, String ruta) {
        if (usuario == null || ruta == null) {
            return false;
        }
        if (usuario.isAdministrador()) {
            return true;
        }
        // Rutas exclusivas de Administrador
        if (ruta.startsWith("/usuarios") || ruta.startsWith("/cursos") || ruta.startsWith("/curso")
                || ruta.startsWith("/programas") || ruta.startsWith("/programa")
                || ruta.startsWith("/modulos") || ruta.startsWith("/modulo")
                || ruta.startsWith("/periodos") || ruta.startsWith("/periodo")
                || ruta.startsWith("/productos") || ruta.startsWith("/producto")) {
            return false;
        }
        // Rutas de Tesorería y Pagos (Tesorería o Administrador)
        if (ruta.startsWith("/tesoreria") || ruta.startsWith("/pagos") || ruta.startsWith("/pago")) {
            return usuario.isTesoreria();
        }
        // Rutas de Gestión de Matrículas, Docentes y Estudiantes (Secretaría o Administrador)
        if (ruta.startsWith("/matricula") || ruta.startsWith("/docentes") || ruta.startsWith("/docente")
                || ruta.startsWith("/personas") || ruta.startsWith("/persona") || ruta.startsWith("/estudiantes")) {
            return usuario.isSecretaria();
        }
        // Organización Académica (Secretaría, Docente o Administrador)
        if (ruta.startsWith("/academico")) {
            return usuario.isSecretaria() || usuario.isDocente();
        }
        // Reportes (Secretaría, Tesorería o Administrador)
        if (ruta.startsWith("/reportes") || ruta.startsWith("/reporte")) {
            return usuario.isSecretaria() || usuario.isTesoreria();
        }
        return true;
    }

    private static String mensajeAccesoDenegado(String ruta) {
        if (ruta.startsWith("/tesoreria") || ruta.startsWith("/pagos") || ruta.startsWith("/pago")) {
            return "Módulo exclusivo para el área de Tesorería o Administrador.";
        }
        if (ruta.startsWith("/matricula") || ruta.startsWith("/docente") || ruta.startsWith("/persona")
                || ruta.startsWith("/estudiantes")) {
            return "Acceso restringido para Secretaría Académica o Administrador.";
        }
        return "No tienes permiso para acceder a esa sección.";
    }

    /**
     * Rutas públicas sin autenticación requerida.
     * Los módulos administrativos (pagos, reportes, usuarios, etc.) son
     * estrictamente privados.
     */
    private boolean esRutaPublica(String ruta) {
        return ruta.equals("/login")
                || ruta.equals("/logout")
                || ruta.startsWith("/assets/")
                || ruta.equals("/")
                || ruta.equals("/portal")
                || ruta.startsWith("/portal/")
                || ruta.equals("/consultar")
                || ruta.startsWith("/consultar/");
    }
}
