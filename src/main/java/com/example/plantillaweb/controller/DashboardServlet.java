package com.example.plantillaweb.controller;

import com.example.plantillaweb.dao.CursoDAO;
import com.example.plantillaweb.dao.DocenteDAO;
import com.example.plantillaweb.dao.EstudianteDAO;
import com.example.plantillaweb.dao.PagoDAO;
import com.example.plantillaweb.dao.PeriodoDAO;
import com.example.plantillaweb.dao.ProgramaDAO;
import com.example.plantillaweb.dao.RolDAO;
import com.example.plantillaweb.dao.SolicitudMatriculaDAO;
import com.example.plantillaweb.dao.UsuarioDAO;
import com.example.plantillaweb.model.PeriodoAcademico;
import com.example.plantillaweb.model.SolicitudMatricula;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Panel de inicio tras el login: muestra únicamente estadísticas y registros reales de SQL Server.
 */
@WebServlet(name = "dashboardServlet", value = "/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(DashboardServlet.class.getName());
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RolDAO rolDAO = new RolDAO();
    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final DocenteDAO docenteDAO = new DocenteDAO();
    private final CursoDAO cursoDAO = new CursoDAO();
    private final ProgramaDAO programaDAO = new ProgramaDAO();
    private final PeriodoDAO periodoDAO = new PeriodoDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final SolicitudMatriculaDAO solicitudDAO = new SolicitudMatriculaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int totalEstudiantes = 0;
        int totalDocentes = 0;
        int totalCursos = 0;
        int totalMatriculas = 0;
        int matriculasActivas = 0;
        int matriculasPendientes = 0;
        int programasVigentes = 0;
        BigDecimal totalIngresos = BigDecimal.ZERO;
        int totalPagos = 0;
        PeriodoAcademico periodoVigente = null;
        List<PeriodoAcademico> periodos = Collections.emptyList();
        List<SolicitudMatricula> matriculasRecientes = Collections.emptyList();

        try {
            totalEstudiantes = estudianteDAO.contarEstudiantes();
            totalDocentes = docenteDAO.contar("");
            totalCursos = cursoDAO.contarCursos();
            totalMatriculas = solicitudDAO.contarTotalMatriculas();
            matriculasActivas = solicitudDAO.contarMatriculasActivas();
            matriculasPendientes = solicitudDAO.contarMatriculasPendientes();
            programasVigentes = programaDAO.listarConOfertaActiva().size();
            totalIngresos = pagoDAO.totalConfirmado();
            totalPagos = pagoDAO.contarTodos();
            periodoVigente = periodoDAO.obtenerPeriodoActivo();
            periodos = periodoDAO.listarPeriodos();

            List<SolicitudMatricula> todas = solicitudDAO.listarMatriculasCompletas();
            matriculasRecientes = todas.size() > 5 ? todas.subList(0, 5) : todas;

            request.setAttribute("totalUsuarios", usuarioDAO.contarActivos());
            request.setAttribute("totalRoles", rolDAO.contar());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Error cargando datos reales en dashboard", e);
        }

        request.setAttribute("estudiantesActivos", totalEstudiantes);
        request.setAttribute("totalDocentes", totalDocentes);
        request.setAttribute("totalCursos", totalCursos);
        request.setAttribute("totalMatriculas", totalMatriculas);
        request.setAttribute("matriculasActivas", matriculasActivas);
        request.setAttribute("matriculasPendientes", matriculasPendientes);
        request.setAttribute("programasVigentes", programasVigentes);
        request.setAttribute("totalIngresos", totalIngresos != null ? totalIngresos : BigDecimal.ZERO);
        request.setAttribute("totalIngresosTexto", "S/ " + String.format("%,.2f", totalIngresos != null ? totalIngresos : BigDecimal.ZERO));
        request.setAttribute("totalPagos", totalPagos);
        request.setAttribute("periodoVigente", periodoVigente);
        request.setAttribute("periodos", periodos.size() > 4 ? periodos.subList(0, 4) : periodos);
        request.setAttribute("matriculasRecientes", matriculasRecientes);

        request.getRequestDispatcher("/WEB-INF/views/dashboard/index.jsp").forward(request, response);
    }
}
