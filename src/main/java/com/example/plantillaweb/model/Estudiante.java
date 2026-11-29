package com.example.plantillaweb.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Estudiante {
    private int idEstudiante;
    private int idUsuario;
    private String tipoDocumento;
    private String numeroDocumento;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private LocalDate fechaNacimiento;
    private String sexo;
    private String telefono;
    private String email;
    private String direccion;
    private String distrito;
    private String provincia;
    private String departamento;
    private boolean estado;
    private LocalDateTime fechaRegistro;
    private int totalMatriculas;
    private String avatar;
    private int edad;
    private String codigoEstudiante;
    private String apoderadoNombres;
    private String apoderadoParentesco;
    private String apoderadoTelefono;
    private String programaActual;

    public Estudiante() {
    }

    public String getProgramaActual() {
        return programaActual != null ? programaActual : "CETPRO Mercedes";
    }

    public void setProgramaActual(String programaActual) {
        this.programaActual = programaActual;
    }

    public int getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(int idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getDistrito() {
        return distrito;
    }

    public void setDistrito(String distrito) {
        this.distrito = distrito;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public int getTotalMatriculas() {
        return totalMatriculas;
    }

    public void setTotalMatriculas(int totalMatriculas) {
        this.totalMatriculas = totalMatriculas;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getCodigoEstudiante() {
        return codigoEstudiante != null ? codigoEstudiante : "";
    }

    public void setCodigoEstudiante(String codigoEstudiante) {
        this.codigoEstudiante = codigoEstudiante;
    }

    public String getApoderadoNombres() {
        return apoderadoNombres;
    }

    public void setApoderadoNombres(String apoderadoNombres) {
        this.apoderadoNombres = apoderadoNombres;
    }

    public String getApoderadoParentesco() {
        return apoderadoParentesco;
    }

    public void setApoderadoParentesco(String apoderadoParentesco) {
        this.apoderadoParentesco = apoderadoParentesco;
    }

    public String getApoderadoTelefono() {
        return apoderadoTelefono;
    }

    public void setApoderadoTelefono(String apoderadoTelefono) {
        this.apoderadoTelefono = apoderadoTelefono;
    }

    public String getNombreCompleto() {
        return (nombres != null ? nombres : "") + " " + (apellidoPaterno != null ? apellidoPaterno : "") + " "
                + (apellidoMaterno != null ? apellidoMaterno : "");
    }
}