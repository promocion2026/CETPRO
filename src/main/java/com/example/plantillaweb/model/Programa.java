package com.example.plantillaweb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Representa un programa de estudio del CETPRO. */
public class Programa {

    /** Estados reconocidos por el sistema para gestión de oferta histórica y nueva. */
    public static final String ESTADO_DISPONIBLE       = "disponible";
    public static final String ESTADO_SIN_VACANTES     = "sin_vacantes";
    public static final String ESTADO_EN_CONFIGURACION = "en_configuracion";
    public static final String ESTADO_HISTORICO        = "historico";
    public static final String ESTADO_INACTIVO         = "inactivo";

    private int idPrograma;
    private String codigo;
    private String nombre;
    private String descripcion;
    private int duracionHoras;
    private String duracionTexto;
    private String requisitos;
    private BigDecimal costoMatricula;
    private String imagen;
    private String estado; // 'disponible', 'sin_vacantes', 'en_configuracion', 'historico', 'inactivo'
    private LocalDateTime fechaRegistro;

    // Calculados en consulta (no columnas directas)
    private int totalVacantes;
    private int vacantesOcupadas;
    private int totalSolicitudes;
    private int totalCursos;
    private int totalTurnos;
    private int totalMatriculas;

    public Programa() {}

    public int getIdPrograma() { return idPrograma; }
    public void setIdPrograma(int idPrograma) { this.idPrograma = idPrograma; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getDuracionHoras() { return duracionHoras; }
    public void setDuracionHoras(int duracionHoras) { this.duracionHoras = duracionHoras; }

    public String getDuracionTexto() { return duracionTexto; }
    public void setDuracionTexto(String duracionTexto) { this.duracionTexto = duracionTexto; }

    public String getRequisitos() { return requisitos; }
    public void setRequisitos(String requisitos) { this.requisitos = requisitos; }

    public BigDecimal getCostoMatricula() { return costoMatricula; }
    public void setCostoMatricula(BigDecimal costoMatricula) { this.costoMatricula = costoMatricula; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public int getTotalVacantes() { return totalVacantes; }
    public void setTotalVacantes(int totalVacantes) { this.totalVacantes = totalVacantes; }

    public int getVacantesOcupadas() { return vacantesOcupadas; }
    public void setVacantesOcupadas(int vacantesOcupadas) { this.vacantesOcupadas = vacantesOcupadas; }

    public int getTotalSolicitudes() { return totalSolicitudes; }
    public void setTotalSolicitudes(int totalSolicitudes) { this.totalSolicitudes = totalSolicitudes; }

    public int getTotalCursos() { return totalCursos; }
    public void setTotalCursos(int totalCursos) { this.totalCursos = totalCursos; }

    public int getTotalTurnos() { return totalTurnos; }
    public void setTotalTurnos(int totalTurnos) { this.totalTurnos = totalTurnos; }

    public int getTotalMatriculas() { return totalMatriculas; }
    public void setTotalMatriculas(int totalMatriculas) { this.totalMatriculas = totalMatriculas; }

    public boolean isDisponible() { return ESTADO_DISPONIBLE.equals(estado); }
    public boolean isSinVacantes() { return ESTADO_SIN_VACANTES.equals(estado); }
    public boolean isEnConfiguracion() { return ESTADO_EN_CONFIGURACION.equals(estado); }
    public boolean isHistorico() { return ESTADO_HISTORICO.equals(estado); }
    public boolean isInactivo() { return ESTADO_INACTIVO.equals(estado); }

    /** Indica si el programa ya cuenta con al menos un curso y un turno activos. */
    public boolean isTieneOfertaCompleta() { return totalCursos > 0 && totalTurnos > 0; }

    /** Devuelve la imagen por defecto si no hay imagen configurada. */
    public String getImagenODefault() {
        if (imagen == null || imagen.isBlank()) return "default-prog.jpg";
        return imagen;
    }
}
