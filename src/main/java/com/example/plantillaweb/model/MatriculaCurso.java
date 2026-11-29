package com.example.plantillaweb.model;

import java.math.BigDecimal;

/**
 * Representa la matrícula individual de un estudiante en un curso o módulo formativo,
 * junto con el docente asignado para impartir dicho curso.
 * Tabla: dbo.matricula_curso
 */
public class MatriculaCurso {

    private int idMatriculaCurso;
    private int idMatricula;
    private int idCurso;
    private Integer idDocente;
    private String tipoCursado; // 'Regular', 'Recuperacion', 'Subsanacion'
    private String estado;      // 'Matriculado', 'Aprobado', 'Desaprobado', 'Retirado'
    private BigDecimal notaFinal;

    // Campos enriquecidos para la ficha/certificado de matrícula
    private String codigoCurso;
    private String nombreCurso;
    private int creditos;
    private int horasSemanales;
    private String semestre;
    private String nombreDocente;
    private String dniDocente;
    private String especialidadDocente;

    public MatriculaCurso() {
        this.tipoCursado = "Regular";
        this.estado = "Matriculado";
    }

    public int getIdMatriculaCurso() {
        return idMatriculaCurso;
    }

    public void setIdMatriculaCurso(int idMatriculaCurso) {
        this.idMatriculaCurso = idMatriculaCurso;
    }

    public int getIdMatricula() {
        return idMatricula;
    }

    public void setIdMatricula(int idMatricula) {
        this.idMatricula = idMatricula;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public Integer getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(Integer idDocente) {
        this.idDocente = idDocente;
    }

    public String getTipoCursado() {
        return tipoCursado;
    }

    public void setTipoCursado(String tipoCursado) {
        this.tipoCursado = tipoCursado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getNotaFinal() {
        return notaFinal;
    }

    public void setNotaFinal(BigDecimal notaFinal) {
        this.notaFinal = notaFinal;
    }

    public String getCodigoCurso() {
        return codigoCurso != null ? codigoCurso : "";
    }

    public void setCodigoCurso(String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public String getNombreCurso() {
        return nombreCurso != null ? nombreCurso : "";
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public int getHorasSemanales() {
        return horasSemanales;
    }

    public void setHorasSemanales(int horasSemanales) {
        this.horasSemanales = horasSemanales;
    }

    public String getSemestre() {
        return semestre != null ? semestre : "I Semestre";
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public String getNombreDocente() {
        return nombreDocente != null && !nombreDocente.isBlank() ? nombreDocente : "Docente por asignar";
    }

    public void setNombreDocente(String nombreDocente) {
        this.nombreDocente = nombreDocente;
    }

    public String getDniDocente() {
        return dniDocente != null ? dniDocente : "";
    }

    public void setDniDocente(String dniDocente) {
        this.dniDocente = dniDocente;
    }

    public String getEspecialidadDocente() {
        return especialidadDocente != null ? especialidadDocente : "";
    }

    public void setEspecialidadDocente(String especialidadDocente) {
        this.especialidadDocente = especialidadDocente;
    }
}
