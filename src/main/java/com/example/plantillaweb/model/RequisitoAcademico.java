package com.example.plantillaweb.model;

import java.time.LocalDateTime;

public class RequisitoAcademico {
    private int idRequisito;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String ciclo; // 'Auxiliar Técnico', 'Técnico', 'Ambos'
    private boolean obligatorio;
    private boolean estado;
    private LocalDateTime fechaRegistro;

    public RequisitoAcademico() {}

    public RequisitoAcademico(int idRequisito, String codigo, String nombre, String descripcion, String ciclo, boolean obligatorio) {
        this.idRequisito = idRequisito;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.ciclo = ciclo;
        this.obligatorio = obligatorio;
        this.estado = true;
    }

    public int getIdRequisito() { return idRequisito; }
    public void setIdRequisito(int idRequisito) { this.idRequisito = idRequisito; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getCiclo() { return ciclo; }
    public void setCiclo(String ciclo) { this.ciclo = ciclo; }

    public boolean isObligatorio() { return obligatorio; }
    public void setObligatorio(boolean obligatorio) { this.obligatorio = obligatorio; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
