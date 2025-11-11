package com.dbtest.model;

import java.sql.Timestamp;

/**
 * Clase que representa la entidad HistorialEjecucion en la base de datos.
 * Registra los logs y mensajes generados durante la ejecución de procesos.
 */
public class HistorialEjecucion {
    private Integer id;
    private Integer solicitudId;
    private String mensaje;
    private String tipoLog; // INFO, WARNING, ERROR, DEBUG
    private Timestamp fechaRegistro;

    // Constructores
    public HistorialEjecucion() {
    }

    public HistorialEjecucion(Integer id, Integer solicitudId, String mensaje, 
                              String tipoLog, Timestamp fechaRegistro) {
        this.id = id;
        this.solicitudId = solicitudId;
        this.mensaje = mensaje;
        this.tipoLog = tipoLog;
        this.fechaRegistro = fechaRegistro;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(Integer solicitudId) {
        this.solicitudId = solicitudId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getTipoLog() {
        return tipoLog;
    }

    public void setTipoLog(String tipoLog) {
        this.tipoLog = tipoLog;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "HistorialEjecucion{" +
                "id=" + id +
                ", solicitudId=" + solicitudId +
                ", mensaje='" + mensaje + '\'' +
                ", tipoLog='" + tipoLog + '\'' +
                ", fechaRegistro=" + fechaRegistro +
                '}';
    }
}
