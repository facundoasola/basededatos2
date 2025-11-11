package com.dbtest.model;

import java.sql.Timestamp;

/**
 * Clase que representa la entidad SolicitudProceso en la base de datos.
 * Registra las solicitudes de ejecución de procesos realizadas por los usuarios.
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

    // Constructores
    public SolicitudProceso() {
    }

    public SolicitudProceso(Integer id, Integer procesoId, Integer usuarioId, String parametros, 
                            String prioridad, String estado, Timestamp fechaSolicitud, 
                            Timestamp fechaInicio, Timestamp fechaFin) {
        this.id = id;
        this.procesoId = procesoId;
        this.usuarioId = usuarioId;
        this.parametros = parametros;
        this.prioridad = prioridad;
        this.estado = estado;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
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

    @Override
    public String toString() {
        return "SolicitudProceso{" +
                "id=" + id +
                ", procesoId=" + procesoId +
                ", usuarioId=" + usuarioId +
                ", parametros='" + parametros + '\'' +
                ", prioridad='" + prioridad + '\'' +
                ", estado='" + estado + '\'' +
                ", fechaSolicitud=" + fechaSolicitud +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                '}';
    }
}
