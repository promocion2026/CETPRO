package com.example.plantillaweb.model;

/**
 * Modelo para las asignaturas y módulos formativos del CETPRO.
 * Corresponde a la tabla dbo.curso.
 */
public class Curso {

    private int idCurso;
    private String codigo;
    private String nombre;
    private int creditos;
    private int horasSemanales;
    private String semestre;
    /** Ciclo académico: 'Auxiliar Técnico', 'Técnico' o 'Ambos'. */
    private String ciclo;
    private int idPrograma;
    private Integer idModuloFormativo;
    private Integer idDocente;
    private Integer idPeriodo;
    private boolean estado;

    // Campos enriquecidos para vistas y reportes (JOIN)
    private String nombrePrograma;
    private String nombreModulo;
    private String codigoModulo;
    private String nombreDocente;
    private String dniDocente;
    private String codigoPeriodo;
    private int totalEstudiantes;

    /** Ciclos válidos reconocidos por el sistema. */
    public static final String CICLO_AUXILIAR  = "Auxiliar Técnico";
    public static final String CICLO_TECNICO   = "Técnico";
    public static final String CICLO_AMBOS     = "Ambos";

    public Curso() {
        this.creditos = 4;
        this.horasSemanales = 6;
        this.semestre = "I Semestre";
        this.ciclo = CICLO_AMBOS;
        this.estado = true;
    }

    public int getIdCurso() { return idCurso; }
    public void setIdCurso(int idCurso) { this.idCurso = idCurso; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }

    public int getHorasSemanales() { return horasSemanales; }
    public void setHorasSemanales(int horasSemanales) { this.horasSemanales = horasSemanales; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public String getCiclo() { return ciclo; }
    public void setCiclo(String ciclo) { this.ciclo = (ciclo != null && !ciclo.isBlank()) ? ciclo : CICLO_AMBOS; }

    public int getIdPrograma() { return idPrograma; }
    public void setIdPrograma(int idPrograma) { this.idPrograma = idPrograma; }

    public Integer getIdModuloFormativo() { return idModuloFormativo; }
    public void setIdModuloFormativo(Integer idModuloFormativo) { this.idModuloFormativo = idModuloFormativo; }

    public String getNombreModulo() { return nombreModulo; }
    public void setNombreModulo(String nombreModulo) { this.nombreModulo = nombreModulo; }

    public String getCodigoModulo() { return codigoModulo; }
    public void setCodigoModulo(String codigoModulo) { this.codigoModulo = codigoModulo; }

    /** Muestra el nombre del módulo o el texto "Sin módulo asignado" si no tiene vínculo. */
    public String getNombreModuloOTexto() {
        if (nombreModulo != null && !nombreModulo.isBlank()) {
            return nombreModulo;
        }
        return "Sin módulo asignado";
    }

    public boolean tieneModulo() {
        return idModuloFormativo != null && idModuloFormativo > 0;
    }

    public Integer getIdDocente() { return idDocente; }
    public void setIdDocente(Integer idDocente) { this.idDocente = idDocente; }

    public Integer getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(Integer idPeriodo) { this.idPeriodo = idPeriodo; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    public String getNombrePrograma() { return nombrePrograma; }
    public void setNombrePrograma(String nombrePrograma) { this.nombrePrograma = nombrePrograma; }

    public String getNombreDocente() { return nombreDocente; }
    public void setNombreDocente(String nombreDocente) { this.nombreDocente = nombreDocente; }

    public String getDniDocente() { return dniDocente; }
    public void setDniDocente(String dniDocente) { this.dniDocente = dniDocente; }

    public String getCodigoPeriodo() { return codigoPeriodo; }
    public void setCodigoPeriodo(String codigoPeriodo) { this.codigoPeriodo = codigoPeriodo; }

    public int getTotalEstudiantes() { return totalEstudiantes; }
    public void setTotalEstudiantes(int totalEstudiantes) { this.totalEstudiantes = totalEstudiantes; }
}
