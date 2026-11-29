package com.example.plantillaweb.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Producto {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private String nombre ;
    private String precio;
    private  String cantidad;
    private  boolean estado;
    private LocalDateTime fecha_creacion;
    private LocalDateTime fecha_actualizacion;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPrecio() {
        return precio;
    }

    public void setPrecio(String precio) {
        this.precio = precio;
    }

    public String getCantidad() {
        return cantidad;
    }

    public void setCantidad(String cantidad) {
        this.cantidad = cantidad;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public LocalDateTime getFecha_creacion() {
        return fecha_creacion;
    }

    public void setFecha_creacion(LocalDateTime fecha_creacion) {
        this.fecha_creacion = fecha_creacion;
    }

    public LocalDateTime getFecha_actualizacion() {
        return fecha_actualizacion;
    }

    public void setFecha_actualizacion(LocalDateTime fecha_actualizacion) {
        this.fecha_actualizacion = fecha_actualizacion;
    }

    /** Fecha de creación ya formateada (dd/MM/yyyy HH:mm), para mostrar directo en la vista. */
    public String getFechaCreacionTexto() {
        return fecha_creacion == null ? "" : fecha_creacion.format(FORMATO_FECHA);
    }

    /** Fecha de última actualización ya formateada, para mostrar directo en la vista. */
    public String getFechaActualizacionTexto() {
        return fecha_actualizacion == null ? "" : fecha_actualizacion.format(FORMATO_FECHA);
    }
}

