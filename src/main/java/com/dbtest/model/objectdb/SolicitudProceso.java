package com.dbtest.model.objectdb;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entidad SolicitudProceso para ObjectDB
 * Representa una solicitud de ejecución de proceso realizada por un usuario
 */
@Entity
public class SolicitudProceso implements Serializable {
    
    @Id
    @GeneratedValue
    private Long idSolicitud;
    
    private String usuarioSolicitante;    // Username del usuario que solicitó
    private LocalDateTime fechaSolicitud;
    private String estado;                // PENDIENTE, EN_PROCESO, COMPLETADA, RECHAZADA, CANCELADA
    private String prioridad;             // BAJA, NORMAL, ALTA, URGENTE
    private String comentarios;
    
    @ManyToOne
    private Proceso proceso;              // Proceso que se solicita ejecutar
    
    // Constructores
    public SolicitudProceso() {
        this.fechaSolicitud = LocalDateTime.now();
        this.estado = "PENDIENTE";
        this.prioridad = "NORMAL";
    }
    
    public SolicitudProceso(String usuarioSolicitante, Proceso proceso) {
        this();
        this.usuarioSolicitante = usuarioSolicitante;
        this.proceso = proceso;
    }
    
    // Getters y Setters
    public Long getIdSolicitud() {
        return idSolicitud;
    }
    
    public void setIdSolicitud(Long idSolicitud) {
        this.idSolicitud = idSolicitud;
    }
    
    public String getUsuarioSolicitante() {
        return usuarioSolicitante;
    }
    
    public void setUsuarioSolicitante(String usuarioSolicitante) {
        this.usuarioSolicitante = usuarioSolicitante;
    }
    
    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }
    
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public String getPrioridad() {
        return prioridad;
    }
    
    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }
    
    public String getComentarios() {
        return comentarios;
    }
    
    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }
    
    public Proceso getProceso() {
        return proceso;
    }
    
    public void setProceso(Proceso proceso) {
        this.proceso = proceso;
    }
    
    @Override
    public String toString() {
        return String.format("SolicitudProceso[id=%d, usuario=%s, proceso=%s, estado=%s, prioridad=%s, fecha=%s]",
                idSolicitud, usuarioSolicitante, 
                proceso != null ? proceso.getNombre() : "N/A", 
                estado, prioridad, fechaSolicitud);
    }
}
