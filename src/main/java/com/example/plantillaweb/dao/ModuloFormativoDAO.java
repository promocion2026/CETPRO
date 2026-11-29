package com.example.plantillaweb.dao;

import com.example.plantillaweb.config.Conexion;
import com.example.plantillaweb.model.ModuloFormativo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para el catálogo de Módulos Formativos (dbo.modulo_formativo).
 * Jerarquía: Programa de estudios -> Ciclo formativo -> Módulo formativo.
 *
 * Seguridad e integridad:
 * - No permite borrado físico (solo cambio de estado / borrado lógico).
 * - Previene duplicados de código o nombre dentro del mismo programa y ciclo.
 * - No asume equivalencias implícitas entre ciclo 'Ambos' y ciclos específicos.
 */
public class ModuloFormativoDAO {

    private static final String SELECT_BASE =
            "SELECT mf.id_modulo_formativo, mf.id_programa, mf.ciclo, mf.codigo, mf.nombre, " +
            "mf.numero_orden, mf.horas_totales, mf.creditos_totales, mf.estado, mf.fecha_registro, " +
            "p.nombre AS nombre_programa, p.codigo AS codigo_programa " +
            "FROM dbo.modulo_formativo mf " +
            "INNER JOIN dbo.programa p ON mf.id_programa = p.id_programa ";

    private ModuloFormativo mapear(ResultSet rs) throws SQLException {
        ModuloFormativo mf = new ModuloFormativo();
        mf.setIdModuloFormativo(rs.getInt("id_modulo_formativo"));
        mf.setIdPrograma(rs.getInt("id_programa"));
        mf.setCiclo(rs.getString("ciclo"));
        mf.setCodigo(rs.getString("codigo"));
        mf.setNombre(rs.getString("nombre"));
        mf.setNumeroOrden(rs.getInt("numero_orden"));

        int horas = rs.getInt("horas_totales");
        mf.setHorasTotales(rs.wasNull() ? null : horas);

        int creditos = rs.getInt("creditos_totales");
        mf.setCreditosTotales(rs.wasNull() ? null : creditos);

        mf.setEstado(rs.getBoolean("estado"));

        Timestamp ts = rs.getTimestamp("fecha_registro");
        if (ts != null) {
            mf.setFechaRegistro(ts.toLocalDateTime());
        }

        mf.setNombrePrograma(rs.getString("nombre_programa"));
        mf.setCodigoPrograma(rs.getString("codigo_programa"));
        return mf;
    }

    /**
     * Lista módulos de un programa filtrados por ciclo estricto.
     * Si ciclo es null, vacío o "Todos", lista todos los ciclos de ese programa.
     * No asume que 'Ambos' equivalga automáticamente a Auxiliar Técnico o Técnico.
     */
    public List<ModuloFormativo> listarPorProgramaYCiclo(int idPrograma, String ciclo) throws SQLException {
        boolean filtrarCiclo = (ciclo != null && !ciclo.isBlank() && !"Todos".equalsIgnoreCase(ciclo.trim()));
        String sql = SELECT_BASE +
                     "WHERE mf.id_programa = ? AND mf.estado = 1 " +
                     (filtrarCiclo ? "AND mf.ciclo = ? " : "") +
                     "ORDER BY mf.numero_orden, mf.codigo";

        List<ModuloFormativo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            if (filtrarCiclo) {
                ps.setString(2, ciclo.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Lista todos los módulos activos de un programa. */
    public List<ModuloFormativo> listarPorPrograma(int idPrograma) throws SQLException {
        return listarPorProgramaYCiclo(idPrograma, null);
    }

    /** Lista todos los módulos formativos registrados en el catálogo. */
    public List<ModuloFormativo> listarTodos() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY p.nombre, mf.ciclo, mf.numero_orden, mf.codigo";
        List<ModuloFormativo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Obtiene un módulo formativo por su ID primario. */
    public ModuloFormativo obtenerPorId(int idModuloFormativo) throws SQLException {
        String sql = SELECT_BASE + "WHERE mf.id_modulo_formativo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idModuloFormativo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * Guarda un nuevo módulo formativo en la base de datos.
     * Retorna true y asigna el id generado si fue exitoso.
     */
    public boolean guardar(ModuloFormativo mf) throws SQLException {
        String sql = "INSERT INTO dbo.modulo_formativo " +
                     "(id_programa, ciclo, codigo, nombre, numero_orden, horas_totales, creditos_totales, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mf.getIdPrograma());
            ps.setString(2, mf.getCiclo() != null ? mf.getCiclo() : ModuloFormativo.CICLO_AMBOS);
            ps.setString(3, mf.getCodigo());
            ps.setString(4, mf.getNombre());
            ps.setInt(5, mf.getNumeroOrden() > 0 ? mf.getNumeroOrden() : 1);

            if (mf.getHorasTotales() != null && mf.getHorasTotales() > 0) {
                ps.setInt(6, mf.getHorasTotales());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            if (mf.getCreditosTotales() != null && mf.getCreditosTotales() > 0) {
                ps.setInt(7, mf.getCreditosTotales());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            ps.setBoolean(8, mf.isEstado());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        mf.setIdModuloFormativo(gk.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    /** Actualiza los datos de un módulo formativo existente. */
    public boolean actualizar(ModuloFormativo mf) throws SQLException {
        String sql = "UPDATE dbo.modulo_formativo SET " +
                     "id_programa = ?, ciclo = ?, codigo = ?, nombre = ?, " +
                     "numero_orden = ?, horas_totales = ?, creditos_totales = ?, estado = ? " +
                     "WHERE id_modulo_formativo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mf.getIdPrograma());
            ps.setString(2, mf.getCiclo() != null ? mf.getCiclo() : ModuloFormativo.CICLO_AMBOS);
            ps.setString(3, mf.getCodigo());
            ps.setString(4, mf.getNombre());
            ps.setInt(5, mf.getNumeroOrden() > 0 ? mf.getNumeroOrden() : 1);

            if (mf.getHorasTotales() != null && mf.getHorasTotales() > 0) {
                ps.setInt(6, mf.getHorasTotales());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            if (mf.getCreditosTotales() != null && mf.getCreditosTotales() > 0) {
                ps.setInt(7, mf.getCreditosTotales());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            ps.setBoolean(8, mf.isEstado());
            ps.setInt(9, mf.getIdModuloFormativo());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cambia el estado del módulo (activar o desactivar).
     * No se permite borrado físico de registros de catálogo.
     */
    public boolean cambiarEstado(int idModuloFormativo, boolean nuevoEstado) throws SQLException {
        String sql = "UPDATE dbo.modulo_formativo SET estado = ? WHERE id_modulo_formativo = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, nuevoEstado);
            ps.setInt(2, idModuloFormativo);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Verifica si ya existe un módulo con el mismo código dentro del mismo programa y ciclo.
     * Excluye el registro propio si se está editando (idExcluir > 0).
     */
    public boolean existeCodigoEnProgramaCiclo(int idPrograma, String ciclo, String codigo, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.modulo_formativo " +
                     "WHERE id_programa = ? AND ciclo = ? AND UPPER(LTRIM(RTRIM(codigo))) = UPPER(LTRIM(RTRIM(?))) " +
                     (idExcluir > 0 ? "AND id_modulo_formativo <> ?" : "");
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            ps.setString(2, ciclo != null ? ciclo.trim() : ModuloFormativo.CICLO_AMBOS);
            ps.setString(3, codigo);
            if (idExcluir > 0) {
                ps.setInt(4, idExcluir);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Verifica si ya existe un módulo con el mismo nombre dentro del mismo programa y ciclo.
     */
    public boolean existeNombreEnProgramaCiclo(int idPrograma, String ciclo, String nombre, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(1) FROM dbo.modulo_formativo " +
                     "WHERE id_programa = ? AND ciclo = ? AND LOWER(LTRIM(RTRIM(nombre))) = LOWER(LTRIM(RTRIM(?))) " +
                     (idExcluir > 0 ? "AND id_modulo_formativo <> ?" : "");
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPrograma);
            ps.setString(2, ciclo != null ? ciclo.trim() : ModuloFormativo.CICLO_AMBOS);
            ps.setString(3, nombre);
            if (idExcluir > 0) {
                ps.setInt(4, idExcluir);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
