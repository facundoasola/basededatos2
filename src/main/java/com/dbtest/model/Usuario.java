package com.dbtest.model;

import java.sql.Timestamp;

/**
 * Clase que representa la entidad Usuario en la base de datos.
 * Contiene información de los usuarios del sistema.
 */
public class Usuario {
    private Integer id;
    private String username;
    private String email;
    private String passwordHash;
    private String nombreCompleto;
    private Integer rolId;
    private Boolean activo;
    private Timestamp fechaRegistro;
    private Timestamp ultimoAcceso;

    // Constructores
    public Usuario() {
    }

    public Usuario(Integer id, String username, String email, String passwordHash, 
                   String nombreCompleto, Integer rolId, Boolean activo, 
                   Timestamp fechaRegistro, Timestamp ultimoAcceso) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.nombreCompleto = nombreCompleto;
        this.rolId = rolId;
        this.activo = activo;
        this.fechaRegistro = fechaRegistro;
        this.ultimoAcceso = ultimoAcceso;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public Integer getRolId() {
        return rolId;
    }

    public void setRolId(Integer rolId) {
        this.rolId = rolId;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Timestamp getUltimoAcceso() {
        return ultimoAcceso;
    }

    public void setUltimoAcceso(Timestamp ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", rolId=" + rolId +
                ", activo=" + activo +
                ", fechaRegistro=" + fechaRegistro +
                ", ultimoAcceso=" + ultimoAcceso +
                '}';
    }
}
