package com.example.plantillaweb.model;

import java.time.LocalDateTime;

public class SolicitudMatricula {
    private int idSolicitud;
    private String codigoSolicitud;
    private int idEstudiante;
    private int idPrograma;
    private int idPeriodo;
    private int idTurnoPrograma;
    private LocalDateTime fechaSolicitud;
    private String estadoSolicitud;
    private String estadoDocumental;
    private String estadoPago;
    private String observacion;
    private int idUsuarioReviso;
    private LocalDateTime fechaRevision;

    private String nombreEstudiante;
    private String documentoEstudiante;
    private String telefonoEstudiante;
    private String emailEstudiante;
    private String nombrePrograma;
    private String nombrePeriodo;
    private String turno;
    private String horario;
    private String nombreUsuarioReviso;

    private String montoPago;
    private String medioPago;
    private String codigoOperacion;
    private String avatar;
    private int idMatricula;
    private int cursosRecuperacion = 0;

    public SolicitudMatricula() {}

    public int getCursosRecuperacion() { return cursosRecuperacion; }
    public void setCursosRecuperacion(int cursosRecuperacion) { this.cursosRecuperacion = cursosRecuperacion; }
    public int getCursosJalados() { return cursosRecuperacion; }
    public void setCursosJalados(int cursosJalados) { this.cursosRecuperacion = cursosJalados; }

    public int getIdMatricula() { return idMatricula; }
    public void setIdMatricula(int idMatricula) { this.idMatricula = idMatricula; }
    public void setAvatarEstudiante(String avatar) { this.avatar = avatar; }

    public int getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(int idSolicitud) { this.idSolicitud = idSolicitud; }

    public String getCodigoSolicitud() { return codigoSolicitud; }
    public void setCodigoSolicitud(String codigoSolicitud) { this.codigoSolicitud = codigoSolicitud; }

    public int getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(int idEstudiante) { this.idEstudiante = idEstudiante; }

    public int getIdPrograma() { return idPrograma; }
    public void setIdPrograma(int idPrograma) { this.idPrograma = idPrograma; }

    public int getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(int idPeriodo) { this.idPeriodo = idPeriodo; }

    public int getIdTurnoPrograma() { return idTurnoPrograma; }
    public void setIdTurnoPrograma(int idTurnoPrograma) { this.idTurnoPrograma = idTurnoPrograma; }

    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public String getEstadoSolicitud() { return estadoSolicitud; }
    public void setEstadoSolicitud(String estadoSolicitud) { this.estadoSolicitud = estadoSolicitud; }

    public String getEstadoDocumental() { return estadoDocumental; }
    public void setEstadoDocumental(String estadoDocumental) { this.estadoDocumental = estadoDocumental; }

    public String getEstadoPago() { return estadoPago; }
    public void setEstadoPago(String estadoPago) { this.estadoPago = estadoPago; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public int getIdUsuarioReviso() { return idUsuarioReviso; }
    public void setIdUsuarioReviso(int idUsuarioReviso) { this.idUsuarioReviso = idUsuarioReviso; }

    public LocalDateTime getFechaRevision() { return fechaRevision; }
    public void setFechaRevision(LocalDateTime fechaRevision) { this.fechaRevision = fechaRevision; }

    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }

    public String getDocumentoEstudiante() { return documentoEstudiante; }
    public void setDocumentoEstudiante(String documentoEstudiante) { this.documentoEstudiante = documentoEstudiante; }

    public String getTelefonoEstudiante() { return telefonoEstudiante; }
    public void setTelefonoEstudiante(String telefonoEstudiante) { this.telefonoEstudiante = telefonoEstudiante; }

    public String getEmailEstudiante() { return emailEstudiante; }
    public void setEmailEstudiante(String emailEstudiante) { this.emailEstudiante = emailEstudiante; }

    public String getNombrePrograma() { return nombrePrograma; }
    public void setNombrePrograma(String nombrePrograma) { this.nombrePrograma = nombrePrograma; }

    public String getNombrePeriodo() { return nombrePeriodo; }
    public void setNombrePeriodo(String nombrePeriodo) { this.nombrePeriodo = nombrePeriodo; }

    public String getTurno() { return turno; }
    public void setTurno(String turno) { this.turno = turno; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public String getNombreUsuarioReviso() { return nombreUsuarioReviso; }
    public void setNombreUsuarioReviso(String nombreUsuarioReviso) { this.nombreUsuarioReviso = nombreUsuarioReviso; }

    public String getMontoPago() { return montoPago; }
    public void setMontoPago(String montoPago) { this.montoPago = montoPago; }

    public String getMedioPago() { return medioPago; }
    public void setMedioPago(String medioPago) { this.medioPago = medioPago; }

    public String getCodigoOperacion() { return codigoOperacion; }
    public void setCodigoOperacion(String codigoOperacion) { this.codigoOperacion = codigoOperacion; }

    // --- MÉTODOS QUE TU SERVLET NECESITA ---
    public String getAvatar() {
        if (avatar != null && !avatar.isBlank()) return avatar;
        if (nombreEstudiante != null) {
            String n = nombreEstudiante.toLowerCase();
            if (n.contains("sofia")) return "sofia.svg";
            if (n.contains("mateo")) return "mateo.svg";
            if (n.contains("valentina")) return "valentina.svg";
            if (n.contains("thiago")) return "thiago.svg";
            if (n.contains("camila")) return "camila.svg";
            if (n.contains("marcos")) return "marcos.svg";
            if (n.contains("elena")) return "elena.svg";
        }
        return "sofia.svg";
    }

    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getClaseEstadoDot() {
        if (estadoSolicitud == null) return "status-pendiente";
        String e = estadoSolicitud.toLowerCase();
        if (e.contains("completad") || e.contains("aprobada")) return "status-completada";
        if (e.contains("pendiente")) return "status-pendiente";
        if (e.contains("proceso") || e.contains("revision")) return "status-en-proceso";
        if (e.contains("cancelad") || e.contains("rechazad")) return "status-cancelada";
        return "status-pendiente";
    }
}