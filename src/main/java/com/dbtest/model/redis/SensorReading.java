package com.dbtest.model.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDateTime;

/**
 * Representa una lectura reciente de sensor almacenada en Redis como caché.
 * Se guarda como String (JSON) en Redis con TTL de 5 minutos.
 * 
 * Key pattern: sensor:{sensorId}:lastReading
 */
public class SensorReading {
    private String sensorId;
    private LocalDateTime timestamp;
    private Double temperatura;
    private Double humedad;
    private String ciudad;
    private String estadoSensor;

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    // Constructores
    public SensorReading() {
    }

    public SensorReading(String sensorId, LocalDateTime timestamp, Double temperatura,
                        Double humedad, String ciudad, String estadoSensor) {
        this.sensorId = sensorId;
        this.timestamp = timestamp;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.ciudad = ciudad;
        this.estadoSensor = estadoSensor;
    }

    // Getters y Setters
    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(Double temperatura) {
        this.temperatura = temperatura;
    }

    public Double getHumedad() {
        return humedad;
    }

    public void setHumedad(Double humedad) {
        this.humedad = humedad;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getEstadoSensor() {
        return estadoSensor;
    }

    public void setEstadoSensor(String estadoSensor) {
        this.estadoSensor = estadoSensor;
    }

    /**
     * Convierte el objeto a JSON para almacenar en Redis.
     */
    public String toJson() {
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializando SensorReading a JSON", e);
        }
    }

    /**
     * Crea un objeto SensorReading desde JSON de Redis.
     */
    public static SensorReading fromJson(String json) {
        try {
            return mapper.readValue(json, SensorReading.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error deserializando SensorReading desde JSON", e);
        }
    }

    @Override
    public String toString() {
        return "SensorReading{" +
                "sensorId='" + sensorId + '\'' +
                ", timestamp=" + timestamp +
                ", temperatura=" + temperatura + "°C" +
                ", humedad=" + humedad + "%" +
                ", ciudad='" + ciudad + '\'' +
                ", estadoSensor='" + estadoSensor + '\'' +
                '}';
    }
}
