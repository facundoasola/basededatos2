package com.dbtest.model.mongo;

import java.util.Date;

/**
 * Clase auxiliar para retornar datos detallados de valores extremos de sensores.
 * Incluye información completa de ubicación y fecha de la medición.
 */
public class ValorExtremo {
    private String ciudad;
    private String pais;
    private Date fecha;
    private Double maxTemp;
    private Double minTemp;
    private Double maxHumedad;
    private Double minHumedad;
    
    // Información adicional de las mediciones extremas
    private String sensorIdMaxTemp;
    private String sensorIdMinTemp;
    private String sensorIdMaxHum;
    private String sensorIdMinHum;
    private Date fechaMaxTemp;
    private Date fechaMinTemp;
    private Date fechaMaxHum;
    private Date fechaMinHum;

    public ValorExtremo() {
    }

    public ValorExtremo(String ciudad, String pais) {
        this.ciudad = ciudad;
        this.pais = pais;
    }

    // Getters y Setters
    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Double getMaxTemp() {
        return maxTemp;
    }

    public void setMaxTemp(Double maxTemp) {
        this.maxTemp = maxTemp;
    }

    public Double getMinTemp() {
        return minTemp;
    }

    public void setMinTemp(Double minTemp) {
        this.minTemp = minTemp;
    }

    public Double getMaxHumedad() {
        return maxHumedad;
    }

    public void setMaxHumedad(Double maxHumedad) {
        this.maxHumedad = maxHumedad;
    }

    public Double getMinHumedad() {
        return minHumedad;
    }

    public void setMinHumedad(Double minHumedad) {
        this.minHumedad = minHumedad;
    }

    public String getSensorIdMaxTemp() {
        return sensorIdMaxTemp;
    }

    public void setSensorIdMaxTemp(String sensorIdMaxTemp) {
        this.sensorIdMaxTemp = sensorIdMaxTemp;
    }

    public String getSensorIdMinTemp() {
        return sensorIdMinTemp;
    }

    public void setSensorIdMinTemp(String sensorIdMinTemp) {
        this.sensorIdMinTemp = sensorIdMinTemp;
    }

    public String getSensorIdMaxHum() {
        return sensorIdMaxHum;
    }

    public void setSensorIdMaxHum(String sensorIdMaxHum) {
        this.sensorIdMaxHum = sensorIdMaxHum;
    }

    public String getSensorIdMinHum() {
        return sensorIdMinHum;
    }

    public void setSensorIdMinHum(String sensorIdMinHum) {
        this.sensorIdMinHum = sensorIdMinHum;
    }

    public Date getFechaMaxTemp() {
        return fechaMaxTemp;
    }

    public void setFechaMaxTemp(Date fechaMaxTemp) {
        this.fechaMaxTemp = fechaMaxTemp;
    }

    public Date getFechaMinTemp() {
        return fechaMinTemp;
    }

    public void setFechaMinTemp(Date fechaMinTemp) {
        this.fechaMinTemp = fechaMinTemp;
    }

    public Date getFechaMaxHum() {
        return fechaMaxHum;
    }

    public void setFechaMaxHum(Date fechaMaxHum) {
        this.fechaMaxHum = fechaMaxHum;
    }

    public Date getFechaMinHum() {
        return fechaMinHum;
    }

    public void setFechaMinHum(Date fechaMinHum) {
        this.fechaMinHum = fechaMinHum;
    }

    @Override
    public String toString() {
        return "ValorExtremo{" +
                "ciudad='" + ciudad + '\'' +
                ", pais='" + pais + '\'' +
                ", maxTemp=" + maxTemp +
                ", minTemp=" + minTemp +
                ", maxHumedad=" + maxHumedad +
                ", minHumedad=" + minHumedad +
                '}';
    }
}
