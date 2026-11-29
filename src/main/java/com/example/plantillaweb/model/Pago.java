package com.example.plantillaweb.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Pago registrado en Tesorería para una solicitud de matrícula. */
public class Pago {

    private int idPago;
    private String codigoPago;
    private int idSolicitud;
    private Integer idMatricula;
    private String concepto;
    private BigDecimal monto;
    private LocalDate fechaPago;
    private String medioPago;
    private String codigoOperacion;
    private String comprobanteArchivo;
    private String estado; // 'Pendiente', 'En revisión', 'Confirmado', 'Rechazado', 'Anulado'
    private Integer idUsuarioValido;
    private LocalDateTime fechaValidacion;
    private String observacion;
    private LocalDateTime fechaRegistro;

    // Joins
    private String nombreEstudiante;
    private String codigoSolicitud;
    private String nombreUsuarioValido;

    public Pago() {}

    public int getIdPago() { return idPago; }
    public void setIdPago(int idPago) { this.idPago = idPago; }

    public String getCodigoPago() { return codigoPago; }
    public void setCodigoPago(String codigoPago) { this.codigoPago = codigoPago; }

    public int getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(int idSolicitud) { this.idSolicitud = idSolicitud; }

    public Integer getIdMatricula() { return idMatricula; }
    public void setIdMatricula(Integer idMatricula) { this.idMatricula = idMatricula; }

    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }

    public String getMedioPago() { return medioPago; }
    public void setMedioPago(String medioPago) { this.medioPago = medioPago; }

    public String getCodigoOperacion() { return codigoOperacion; }
    public void setCodigoOperacion(String codigoOperacion) { this.codigoOperacion = codigoOperacion; }

    public String getComprobanteArchivo() { return comprobanteArchivo; }
    public void setComprobanteArchivo(String comprobanteArchivo) { this.comprobanteArchivo = comprobanteArchivo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getIdUsuarioValido() { return idUsuarioValido; }
    public void setIdUsuarioValido(Integer idUsuarioValido) { this.idUsuarioValido = idUsuarioValido; }

    public LocalDateTime getFechaValidacion() { return fechaValidacion; }
    public void setFechaValidacion(LocalDateTime fechaValidacion) { this.fechaValidacion = fechaValidacion; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }

    public String getCodigoSolicitud() { return codigoSolicitud; }
    public void setCodigoSolicitud(String codigoSolicitud) { this.codigoSolicitud = codigoSolicitud; }

    public String getNombreUsuarioValido() { return nombreUsuarioValido; }
    public void setNombreUsuarioValido(String nombreUsuarioValido) { this.nombreUsuarioValido = nombreUsuarioValido; }

    /** CSS badge color based on estado. */
    public String getBadgeEstado() {
        if (estado == null) return "secondary";
        return switch (estado) {
            case "Confirmado" -> "success";
            case "En revisión" -> "warning";
            case "Rechazado", "Anulado" -> "danger";
            default -> "secondary";
        };
    }
}
