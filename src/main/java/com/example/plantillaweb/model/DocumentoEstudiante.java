package com.example.plantillaweb.model;

import java.time.LocalDateTime;

public class DocumentoEstudiante {
    private int idDocumento;
    private int idEstudiante;
    private Integer idMatricula;
    private Integer idRequisito;
    private String nombreRequisito;
    private String nombreOriginal;
    private String nombreArchivo;
    private String rutaArchivo;
    private String tipoMime;
    private long tamanioBytes;
    private String estado; // 'Pendiente', 'Presentado', 'En revisión', 'Aprobado', 'Observado', 'Rechazado'
    private String observaciones;
    private LocalDateTime fechaSubida;
    private LocalDateTime fechaRevision;
    private Integer idUsuarioReviso;

    public DocumentoEstudiante() {}

    public int getIdDocumento() { return idDocumento; }
    public void setIdDocumento(int idDocumento) { this.idDocumento = idDocumento; }

    public int getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(int idEstudiante) { this.idEstudiante = idEstudiante; }

    public Integer getIdMatricula() { return idMatricula; }
    public void setIdMatricula(Integer idMatricula) { this.idMatricula = idMatricula; }

    public Integer getIdRequisito() { return idRequisito; }
    public void setIdRequisito(Integer idRequisito) { this.idRequisito = idRequisito; }

    public String getNombreRequisito() { return nombreRequisito; }
    public void setNombreRequisito(String nombreRequisito) { this.nombreRequisito = nombreRequisito; }

    public String getNombreOriginal() { return nombreOriginal; }
    public void setNombreOriginal(String nombreOriginal) { this.nombreOriginal = nombreOriginal; }

    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }

    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }

    public String getTipoMime() { return tipoMime; }
    public void setTipoMime(String tipoMime) { this.tipoMime = tipoMime; }

    public long getTamanioBytes() { return tamanioBytes; }
    public void setTamanioBytes(long tamanioBytes) { this.tamanioBytes = tamanioBytes; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaSubida() { return fechaSubida; }
    public void setFechaSubida(LocalDateTime fechaSubida) { this.fechaSubida = fechaSubida; }

    public LocalDateTime getFechaRevision() { return fechaRevision; }
    public void setFechaRevision(LocalDateTime fechaRevision) { this.fechaRevision = fechaRevision; }

    public Integer getIdUsuarioReviso() { return idUsuarioReviso; }
    public void setIdUsuarioReviso(Integer idUsuarioReviso) { this.idUsuarioReviso = idUsuarioReviso; }
}
