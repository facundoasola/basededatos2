package com.dbtest.model.mongo;

import org.bson.types.ObjectId;

import java.util.Date;

/**
 * Documento de MongoDB que registra alertas históricas.
 * Colección: alertLog
 * 
 * Guarda el historial completo de todas las alertas emitidas
 * tanto climáticas como técnicas de los sensores.
 */
public class AlertLog {
    private ObjectId id;
    private String sensorId;
    private String tipo; // climática o técnica
    private String descripcion;
    private Date fechaHora;
    private Boolean resuelta;

    // Constructores
    public AlertLog() {
    }

    public AlertLog(ObjectId id, String sensorId, String tipo, String descripcion, 
                    Date fechaHora, Boolean resuelta) {
        this.id = id;
        this.sensorId = sensorId;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
        this.resuelta = resuelta;
    }

    // Getters y Setters
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Boolean getResuelta() {
        return resuelta;
    }

    public void setResuelta(Boolean resuelta) {
        this.resuelta = resuelta;
    }

    @Override
    public String toString() {
        return "AlertLog{" +
                "id=" + id +
                ", sensorId='" + sensorId + '\'' +
                ", tipo='" + tipo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", fechaHora=" + fechaHora +
                ", resuelta=" + resuelta +
                '}';
    }
}
