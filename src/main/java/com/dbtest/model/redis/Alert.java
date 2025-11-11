package com.dbtest.model.redis;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDateTime;

/**
 * Representa una alerta en tiempo real almacenada en una cola Redis.
 * Se guarda como elemento en Redis List (cola FIFO).
 * 
 * Key: alertsQueue
 */
public class Alert {
    private String sensorId;
    private String tipo;         // climatica, tecnica, sistema
    private String nivel;        // leve, media, critica
    private String mensaje;
    private LocalDateTime timestamp;

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    // Constructores
    public Alert() {
    }

    public Alert(String sensorId, String tipo, String nivel, String mensaje, LocalDateTime timestamp) {
        this.sensorId = sensorId;
        this.tipo = tipo;
        this.nivel = nivel;
        this.mensaje = mensaje;
        this.timestamp = timestamp;
    }

    // Getters y Setters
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

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Convierte el objeto a JSON para almacenar en Redis.
     */
    public String toJson() {
        try {
            return mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializando Alert a JSON", e);
        }
    }

    /**
     * Crea un objeto Alert desde JSON de Redis.
     */
    public static Alert fromJson(String json) {
        try {
            return mapper.readValue(json, Alert.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error deserializando Alert desde JSON", e);
        }
    }

    @Override
    public String toString() {
        return "Alert{" +
                "sensorId='" + sensorId + '\'' +
                ", tipo='" + tipo + '\'' +
                ", nivel='" + nivel + '\'' +
                ", mensaje='" + mensaje + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
