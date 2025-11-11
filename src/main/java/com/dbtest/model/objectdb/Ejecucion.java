package com.dbtest.model.objectdb;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Ejecucion para ObjectDB
 * Representa una ejecución concreta de un proceso
 * Mantiene trazabilidad completa del resultado, duración, alertas generadas, etc.
 */
@Entity
public class Ejecucion implements Serializable {
    
    @Id
    @GeneratedValue
    private Long idEjecucion;
    
    private LocalDateTime fechaEjecucion;
    private LocalDateTime fechaFinalizacion;
    private String resultado;             // Mensaje de resultado
    private String estado;                // PENDIENTE, EN_PROCESO, COMPLETADO, ERROR, CANCELADO
    private long duracionSegundos;        // Duración de la ejecución en segundos
    private String usuarioEjecutor;       // Usuario que ejecutó el proceso
    
    @ManyToOne
    private Proceso proceso;              // Proceso al que pertenece esta ejecución
    
    @ManyToOne(cascade = CascadeType.ALL)
    private SolicitudProceso solicitud;   // Solicitud que originó esta ejecución (opcional)
    
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Alerta> alertasGeneradas = new ArrayList<>();
    
    // Constructores
    public Ejecucion() {
        this.fechaEjecucion = LocalDateTime.now();
        this.estado = "PENDIENTE";
        this.duracionSegundos = 0;
    }
    
    public Ejecucion(Proceso proceso, String usuarioEjecutor) {
        this();
        this.proceso = proceso;
        this.usuarioEjecutor = usuarioEjecutor;
    }
    
    // Métodos de utilidad
    public void addAlerta(Alerta alerta) {
        alertasGeneradas.add(alerta);
    }
    
    public void marcarInicio() {
        this.fechaEjecucion = LocalDateTime.now();
        this.estado = "EN_PROCESO";
    }
    
    public void marcarCompletado(String resultado) {
        this.fechaFinalizacion = LocalDateTime.now();
        this.resultado = resultado;
        this.estado = "COMPLETADO";
        calcularDuracion();
    }
    
    public void marcarError(String mensajeError) {
        this.fechaFinalizacion = LocalDateTime.now();
        this.resultado = mensajeError;
        this.estado = "ERROR";
        calcularDuracion();
    }
    
    private void calcularDuracion() {
        if (fechaEjecucion != null && fechaFinalizacion != null) {
            this.duracionSegundos = Duration.between(fechaEjecucion, fechaFinalizacion).getSeconds();
        }
    }
    
    public int getTotalAlertas() {
        return (alertasGeneradas != null) ? alertasGeneradas.size() : 0;
    }
    
    public long getAlertasCriticas() {
        if (alertasGeneradas == null) return 0;
        return alertasGeneradas.stream()
                .filter(a -> "CRITICA".equals(a.getNivel()))
                .count();
    }
    
    // Getters y Setters
    public Long getIdEjecucion() {
        return idEjecucion;
    }
    
    public void setIdEjecucion(Long idEjecucion) {
        this.idEjecucion = idEjecucion;
    }
    
    public LocalDateTime getFechaEjecucion() {
        return fechaEjecucion;
    }
    
    public void setFechaEjecucion(LocalDateTime fechaEjecucion) {
        this.fechaEjecucion = fechaEjecucion;
    }
    
    public LocalDateTime getFechaFinalizacion() {
        return fechaFinalizacion;
    }
    
    public void setFechaFinalizacion(LocalDateTime fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }
    
    public String getResultado() {
        return resultado;
    }
    
    public void setResultado(String resultado) {
        this.resultado = resultado;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public long getDuracionSegundos() {
        return duracionSegundos;
    }
    
    public void setDuracionSegundos(long duracionSegundos) {
        this.duracionSegundos = duracionSegundos;
    }
    
    public String getUsuarioEjecutor() {
        return usuarioEjecutor;
    }
    
    public void setUsuarioEjecutor(String usuarioEjecutor) {
        this.usuarioEjecutor = usuarioEjecutor;
    }
    
    public Proceso getProceso() {
        return proceso;
    }
    
    public void setProceso(Proceso proceso) {
        this.proceso = proceso;
    }
    
    public SolicitudProceso getSolicitud() {
        return solicitud;
    }
    
    public void setSolicitud(SolicitudProceso solicitud) {
        this.solicitud = solicitud;
    }
    
    public List<Alerta> getAlertasGeneradas() {
        return alertasGeneradas;
    }
    
    public void setAlertasGeneradas(List<Alerta> alertasGeneradas) {
        this.alertasGeneradas = alertasGeneradas;
    }
    
    @Override
    public String toString() {
        int numAlertas = (alertasGeneradas != null) ? alertasGeneradas.size() : 0;
        return String.format("Ejecucion[id=%d, proceso=%s, estado=%s, resultado=%s, alertas=%d, duracion=%ds]",
                idEjecucion, 
                proceso != null ? proceso.getNombre() : "N/A",
                estado, resultado, numAlertas, duracionSegundos);
    }
}
