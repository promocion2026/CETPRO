package com.example.plantillaweb.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Periodo académico del CETPRO. */
public class PeriodoAcademico {

    private int idPeriodo;
    private String codigo;
    private String nombre;
    private int anioAcademico;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private boolean estado;

    public PeriodoAcademico() {
        this.anioAcademico = 2025;
        this.estado = true;
    }

    public int getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(int idPeriodo) { this.idPeriodo = idPeriodo; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getAnioAcademico() { return anioAcademico; }
    public void setAnioAcademico(int anioAcademico) { this.anioAcademico = anioAcademico; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
