package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.AuditoriaDAO;
import com.example.plantillaweb.dao.ProductoDAO;
import com.example.plantillaweb.model.Producto;
import com.example.plantillaweb.model.Usuario;
import com.example.plantillaweb.util.Flash;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * CRUD de productos. Mismo patrón que PersonaServlet: GET solo muestra, POST solo modifica,
 * crear/editar ocurre en un modal dentro de lista.jsp.
 */
@WebServlet(name = "productoServlet", value = "/productos")
public class ProductoServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ProductoServlet.class.getName());
    // Igual que en Personas: se trae todo de una vez para que DataTables (buscador, orden y
    // paginado) trabaje sobre el listado completo en el navegador.
    private static final int POR_PAGINA = 5000;

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final AuditoriaDAO auditoriaDAO = new AuditoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            mostrarLista(request, response, new Producto(), false);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error consultando productos", e);
            Flash.error(request, "No se pudo cargar la información de productos.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("guardar".equals(accion)) {
                guardar(request, response);
            } else if ("eliminar".equals(accion)) {
                eliminar(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/productos");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error guardando el producto", e);
            Flash.error(request, "Ocurrió un error al guardar los datos.");
            response.sendRedirect(request.getContextPath() + "/productos");
        }
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response, Producto producto,
            boolean abrirModal) throws SQLException, ServletException, IOException {
        String buscar = request.getParameter("buscar");
        int pagina = Math.max(parseEntero(request.getParameter("pagina"), 1), 1);

        int total = productoDAO.contar(buscar);
        int totalPaginas = Math.max((int) Math.ceil(total / (double) POR_PAGINA), 1);
        pagina = Math.min(pagina, totalPaginas);

        request.setAttribute("productos", productoDAO.listar(buscar, pagina, POR_PAGINA));
        request.setAttribute("buscar", buscar == null ? "" : buscar);
        request.setAttribute("pagina", pagina);
        request.setAttribute("totalPaginas", totalPaginas);
        request.setAttribute("producto", producto);
        request.setAttribute("abrirModal", abrirModal);
        request.getRequestDispatcher("/WEB-INF/views/productos/lista.jsp").forward(request, response);
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = parseEntero(request.getParameter("id"), 0);

        Producto p = new Producto();
        p.setId(id);
        p.setNombre(valor(request.getParameter("nombre")));
        p.setPrecio(valor(request.getParameter("precio")));
        p.setCantidad(valor(request.getParameter("cantidad")));

        String error = validar(p);
        if (error != null) {
            Flash.error(request, error);
            mostrarLista(request, response, p, true);
            return;
        }

        Usuario u = (Usuario) request.getSession().getAttribute("usuario");
        Integer idUsr = u != null ? u.getIdUsuario() : null;
        if (id == 0) {
            productoDAO.insertar(p);
            auditoriaDAO.registrar("producto", "CREAR", null, "Producto creado: " + p.getNombre(), idUsr, request.getRemoteAddr());
            Flash.exito(request, "Producto creado correctamente.");
        } else {
            productoDAO.actualizar(p);
            auditoriaDAO.registrar("producto", "ACTUALIZAR", id, "Producto actualizado: " + p.getNombre(), idUsr, request.getRemoteAddr());
            Flash.exito(request, "Producto actualizado correctamente.");
        }
        response.sendRedirect(request.getContextPath() + "/productos");
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = parseEntero(request.getParameter("id"), 0);
        productoDAO.eliminar(id);
        Usuario u = (Usuario) request.getSession().getAttribute("usuario");
        auditoriaDAO.registrar("producto", "ELIMINAR", id, "Producto eliminado ID=" + id,
                u != null ? u.getIdUsuario() : null, request.getRemoteAddr());
        Flash.exito(request, "Producto eliminado correctamente.");
        response.sendRedirect(request.getContextPath() + "/productos");
    }

    /** Validaciones de servidor. Devuelve el mensaje de error, o null si todo está bien. */
    private String validar(Producto p) {
        if (p.getNombre().isBlank() || p.getPrecio().isBlank() || p.getCantidad().isBlank()) {
            return "Todos los campos son obligatorios.";
        }
        if (!p.getPrecio().matches("\\d+(\\.\\d{1,2})?")) {
            return "El precio debe ser un número válido (ej. 19.90).";
        }
        if (!p.getCantidad().matches("\\d+")) {
            return "La cantidad debe ser un número entero.";
        }
        return null;
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private int parseEntero(String texto, int porDefecto) {
        try {
            return texto == null ? porDefecto : Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
