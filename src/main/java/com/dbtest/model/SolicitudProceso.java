package com.dbtest.model;

import java.sql.Timestamp;

/**
 * Modelo que representa una Solicitud de Proceso por parte de un usuario.
 * Registra cada vez que un usuario ejecuta una consulta/proceso.
 */
public class SolicitudProceso {
    private Integer id;
    private Integer procesoId;
    private Integer usuarioId;
    private String parametros;
    private String prioridad; // BAJA, NORMAL, ALTA, CRITICA
    private String estado; // PENDIENTE, EN_PROCESO, COMPLETADO, ERROR, CANCELADO
    private Timestamp fechaSolicitud;
    private Timestamp fechaInicio;
    private Timestamp fechaFin;

    // Datos denormalizados para consultas
    private String procesoNombre;
    private String usuarioNombre;

    // Constructores
    public SolicitudProceso() {
    }

    public SolicitudProceso(Integer procesoId, Integer usuarioId, String parametros, String prioridad) {
        this.procesoId = procesoId;
        this.usuarioId = usuarioId;
        this.parametros = parametros;
        this.prioridad = prioridad;
        this.estado = "PENDIENTE";
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProcesoId() {
        return procesoId;
    }

    public void setProcesoId(Integer procesoId) {
        this.procesoId = procesoId;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getParametros() {
        return parametros;
    }

    public void setParametros(String parametros) {
        this.parametros = parametros;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Timestamp getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Timestamp fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public Timestamp getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Timestamp fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Timestamp getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Timestamp fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getProcesoNombre() {
        return procesoNombre;
    }

    public void setProcesoNombre(String procesoNombre) {
        this.procesoNombre = procesoNombre;
    }

    public String getUsuarioNombre() {
        return usuarioNombre;
    }

    public void setUsuarioNombre(String usuarioNombre) {
        this.usuarioNombre = usuarioNombre;
    }

    @Override
    public String toString() {
        return "SolicitudProceso{" +
                "id=" + id +
                ", procesoId=" + procesoId +
                ", usuarioId=" + usuarioId +
                ", prioridad='" + prioridad + '\'' +
                ", estado='" + estado + '\'' +
                ", fechaSolicitud=" + fechaSolicitud +
                ", procesoNombre='" + procesoNombre + '\'' +
                '}';
    }
}
