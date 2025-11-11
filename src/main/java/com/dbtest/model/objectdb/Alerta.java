package com.dbtest.model.objectdb;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entidad Alerta para ObjectDB
 * Representa una alerta generada durante la ejecución de un proceso
 */
@Entity
public class Alerta implements Serializable {
    
    @Id
    @GeneratedValue
    private Long idAlerta;
    
    private String tipo;              // sensor, climatica, tecnica, sistema
    private String descripcion;
    private LocalDateTime fecha;
    private String estado;            // PENDIENTE, EN_REVISION, RESUELTA, IGNORADA
    private String nivel;             // BAJA, MEDIA, ALTA, CRITICA
    private String sensorId;          // ID del sensor que generó la alerta (opcional)
    
    // Constructores
    public Alerta() {
        this.fecha = LocalDateTime.now();
        this.estado = "PENDIENTE";
    }
    
    public Alerta(String tipo, String descripcion, String nivel) {
        this();
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.nivel = nivel;
    }
    
    // Getters y Setters
    public Long getIdAlerta() {
        return idAlerta;
    }
    
    public void setIdAlerta(Long idAlerta) {
        this.idAlerta = idAlerta;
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
    
    public LocalDateTime getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getNivel() {
        return nivel;
    }
    
    public void setNivel(String nivel) {
        this.nivel = nivel;
    }
    
    public String getSensorId() {
        return sensorId;
    }
    
    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }
    
    @Override
    public String toString() {
        return String.format("Alerta[id=%d, tipo=%s, nivel=%s, descripcion=%s, estado=%s, fecha=%s]",
                idAlerta, tipo, nivel, descripcion, estado, fecha);
    }
}
