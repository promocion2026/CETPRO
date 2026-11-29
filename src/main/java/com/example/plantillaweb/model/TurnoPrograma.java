package com.example.plantillaweb.model;

/** Turno y cupos para un programa en un periodo académico. */
public class TurnoPrograma {

    private int idTurnoPrograma;
    private int idPrograma;
    private int idPeriodo;
    private String turno;   // 'Mañana', 'Tarde', 'Noche'
    private String dias;
    private String horario;
    private int vacantesTotales;
    private int vacantesOcupadas;
    private boolean estado;

    // Joins
    private String nombrePrograma;
    private String nombrePeriodo;

    public TurnoPrograma() {}

    public int getIdTurnoPrograma() { return idTurnoPrograma; }
    public void setIdTurnoPrograma(int idTurnoPrograma) { this.idTurnoPrograma = idTurnoPrograma; }

    public int getIdPrograma() { return idPrograma; }
    public void setIdPrograma(int idPrograma) { this.idPrograma = idPrograma; }

    public int getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(int idPeriodo) { this.idPeriodo = idPeriodo; }

    public String getTurno() { return turno; }
    public void setTurno(String turno) { this.turno = turno; }

    public String getDias() { return dias; }
    public void setDias(String dias) { this.dias = dias; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public int getVacantesTotales() { return vacantesTotales; }
    public void setVacantesTotales(int vacantesTotales) { this.vacantesTotales = vacantesTotales; }

    public int getVacantesOcupadas() { return vacantesOcupadas; }
    public void setVacantesOcupadas(int vacantesOcupadas) { this.vacantesOcupadas = vacantesOcupadas; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    public String getNombrePrograma() { return nombrePrograma; }
    public void setNombrePrograma(String nombrePrograma) { this.nombrePrograma = nombrePrograma; }

    public String getNombrePeriodo() { return nombrePeriodo; }
    public void setNombrePeriodo(String nombrePeriodo) { this.nombrePeriodo = nombrePeriodo; }

    public int getVacantesDisponibles() {
        return Math.max(0, vacantesTotales - vacantesOcupadas);
    }

    public boolean hayCupo() {
        return estado && getVacantesDisponibles() > 0;
    }
}
