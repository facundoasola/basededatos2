package com.dbtest.model.mongo;

import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Documento principal de MongoDB que representa datos de sensores meteorológicos.
 * Colección: sensorData
 * 
 * Contiene información de lecturas de sensores con su ubicación,
 * valores medidos y alertas asociadas.
 */
public class SensorData {
    private ObjectId id;
    private String sensorId;
    private String tipo; // temperatura o humedad
    private Ubicacion ubicacion;
    private Date fechaHora;
    private Valores valores;
    private String estadoSensor; // activo, inactivo, falla
    private List<Alerta> alertas;

    // Constructores
    public SensorData() {
        this.alertas = new ArrayList<>();
    }

    public SensorData(ObjectId id, String sensorId, String tipo, Ubicacion ubicacion, 
                      Date fechaHora, Valores valores, String estadoSensor, List<Alerta> alertas) {
        this.id = id;
        this.sensorId = sensorId;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.fechaHora = fechaHora;
        this.valores = valores;
        this.estadoSensor = estadoSensor;
        this.alertas = alertas != null ? alertas : new ArrayList<>();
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

    public Ubicacion getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Valores getValores() {
        return valores;
    }

    public void setValores(Valores valores) {
        this.valores = valores;
    }

    public String getEstadoSensor() {
        return estadoSensor;
    }

    public void setEstadoSensor(String estadoSensor) {
        this.estadoSensor = estadoSensor;
    }

    public List<Alerta> getAlertas() {
        return alertas;
    }

    public void setAlertas(List<Alerta> alertas) {
        this.alertas = alertas;
    }

    public void addAlerta(Alerta alerta) {
        if (this.alertas == null) {
            this.alertas = new ArrayList<>();
        }
        this.alertas.add(alerta);
    }

    @Override
    public String toString() {
        return "SensorData{" +
                "id=" + id +
                ", sensorId='" + sensorId + '\'' +
                ", tipo='" + tipo + '\'' +
                ", ubicacion=" + ubicacion +
                ", fechaHora=" + fechaHora +
                ", valores=" + valores +
                ", estadoSensor='" + estadoSensor + '\'' +
                ", alertas=" + (alertas != null ? alertas.size() : 0) + " alertas" +
                '}';
    }
}
