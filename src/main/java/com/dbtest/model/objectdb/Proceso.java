package com.dbtest.model.objectdb;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Proceso para ObjectDB
 * Representa un tipo de proceso que puede ser ejecutado múltiples veces
 * (ej: "Informe mensual", "Exportación de datos", "Backup diario")
 */
@Entity
public class Proceso implements Serializable {
    
    @Id
    @GeneratedValue
    private Long idProceso;
    
    private String nombre;
    private String descripcion;
    private String tipoProceso;           // REPORTE, EXPORTACION, LIMPIEZA, BACKUP, ANALISIS
    private double costo;                 // Costo estimado de ejecución
    private boolean activo;
    private LocalDateTime fechaCreacion;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "proceso", fetch = FetchType.EAGER)
    private List<Ejecucion> ejecuciones = new ArrayList<>();
    
    // Constructores
    public Proceso() {
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;
        this.costo = 0.0;
    }
    
    public Proceso(String nombre, String tipoProceso, double costo) {
        this();
        this.nombre = nombre;
        this.tipoProceso = tipoProceso;
        this.costo = costo;
    }
    
    // Métodos de utilidad
    public void addEjecucion(Ejecucion ejecucion) {
        ejecuciones.add(ejecucion);
        ejecucion.setProceso(this);
    }
    
    public int getTotalEjecuciones() {
        return (ejecuciones != null) ? ejecuciones.size() : 0;
    }
    
    public long getEjecucionesExitosas() {
        if (ejecuciones == null) return 0;
        return ejecuciones.stream()
                .filter(e -> "COMPLETADO".equals(e.getEstado()))
                .count();
    }
    
    public long getEjecucionesConError() {
        if (ejecuciones == null) return 0;
        return ejecuciones.stream()
                .filter(e -> "ERROR".equals(e.getEstado()))
                .count();
    }
    
    // Getters y Setters
    public Long getIdProceso() {
        return idProceso;
    }
    
    public void setIdProceso(Long idProceso) {
        this.idProceso = idProceso;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getTipoProceso() {
        return tipoProceso;
    }
    
    public void setTipoProceso(String tipoProceso) {
        this.tipoProceso = tipoProceso;
    }
    
    public double getCosto() {
        return costo;
    }
    
    public void setCosto(double costo) {
        this.costo = costo;
    }
    
    public boolean isActivo() {
        return activo;
    }
    
    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public List<Ejecucion> getEjecuciones() {
        return ejecuciones;
    }
    
    public void setEjecuciones(List<Ejecucion> ejecuciones) {
        this.ejecuciones = ejecuciones;
    }
    
    @Override
    public String toString() {
        int numEjecuciones = (ejecuciones != null) ? ejecuciones.size() : 0;
        return String.format("Proceso[id=%d, nombre=%s, tipo=%s, costo=%.2f, activo=%s, ejecuciones=%d]",
                idProceso, nombre, tipoProceso, costo, activo, numEjecuciones);
    }
}
