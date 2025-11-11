package com.dbtest.model;

import java.sql.Timestamp;

/**
 * Clase que representa la entidad Sesion en la base de datos.
 * Almacena información sobre las sesiones activas de los usuarios.
 */
public class Sesion {
    private Integer id;
    private Integer usuarioId;
    private String token;
    private String ipAddress;
    private String userAgent;
    private Timestamp fechaInicio;
    private Timestamp fechaExpiracion;
    private Boolean activa;

    // Constructores
    public Sesion() {
    }

    public Sesion(Integer id, Integer usuarioId, String token, String ipAddress, 
                  String userAgent, Timestamp fechaInicio, Timestamp fechaExpiracion, Boolean activa) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.token = token;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.fechaInicio = fechaInicio;
        this.fechaExpiracion = fechaExpiracion;
        this.activa = activa;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Timestamp getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Timestamp fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Timestamp getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(Timestamp fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    @Override
    public String toString() {
        return "Sesion{" +
                "id=" + id +
                ", usuarioId=" + usuarioId +
                ", token='" + token + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", userAgent='" + userAgent + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaExpiracion=" + fechaExpiracion +
                ", activa=" + activa +
                '}';
    }
}
