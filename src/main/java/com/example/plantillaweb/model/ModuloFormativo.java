package com.example.plantillaweb.model;

import java.time.LocalDateTime;

/**
 * Representa un Módulo Formativo del catálogo del CETPRO.
 * Corresponde a la tabla dbo.modulo_formativo.
 *
 * Jerarquía: Programa -> Ciclo -> Módulo Formativo -> Unidades Didácticas (Cursos).
 */
public class ModuloFormativo {

    public static final String CICLO_AUXILIAR = "Auxiliar Técnico";
    public static final String CICLO_TECNICO  = "Técnico";
    public static final String CICLO_AMBOS    = "Ambos";

    private int idModuloFormativo;
    private int idPrograma;
    private String ciclo;
    private String codigo;
    private String nombre;
    private int numeroOrden;
    private Integer horasTotales;
    private Integer creditosTotales;
    private boolean estado;
    private LocalDateTime fechaRegistro;

    // Campos enriquecidos para consultas y vistas (JOIN)
    private String nombrePrograma;
    private String codigoPrograma;
    private int totalCursos;

    public ModuloFormativo() {
        this.ciclo = CICLO_AMBOS;
        this.numeroOrden = 1;
        this.estado = true;
    }

    public int getIdModuloFormativo() { return idModuloFormativo; }
    public void setIdModuloFormativo(int idModuloFormativo) { this.idModuloFormativo = idModuloFormativo; }

    public int getIdPrograma() { return idPrograma; }
    public void setIdPrograma(int idPrograma) { this.idPrograma = idPrograma; }

    public String getCiclo() { return ciclo; }
    public void setCiclo(String ciclo) {
        this.ciclo = (ciclo != null && !ciclo.isBlank()) ? ciclo.trim() : CICLO_AMBOS;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        this.codigo = (codigo != null) ? codigo.trim() : null;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = (nombre != null) ? nombre.trim() : null;
    }

    public int getNumeroOrden() { return numeroOrden; }
    public void setNumeroOrden(int numeroOrden) { this.numeroOrden = numeroOrden; }

    public Integer getHorasTotales() { return horasTotales; }
    public void setHorasTotales(Integer horasTotales) { this.horasTotales = horasTotales; }

    public Integer getCreditosTotales() { return creditosTotales; }
    public void setCreditosTotales(Integer creditosTotales) { this.creditosTotales = creditosTotales; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getNombrePrograma() { return nombrePrograma; }
    public void setNombrePrograma(String nombrePrograma) { this.nombrePrograma = nombrePrograma; }

    public String getCodigoPrograma() { return codigoPrograma; }
    public void setCodigoPrograma(String codigoPrograma) { this.codigoPrograma = codigoPrograma; }

    public int getTotalCursos() { return totalCursos; }
    public void setTotalCursos(int totalCursos) { this.totalCursos = totalCursos; }
}
