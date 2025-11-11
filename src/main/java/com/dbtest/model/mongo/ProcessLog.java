package com.dbtest.model.mongo;

import org.bson.types.ObjectId;

import java.util.Date;
import java.util.Map;

/**
 * Documento de MongoDB que registra la ejecución de procesos.
 * Colección: processLog
 * 
 * Almacena información sobre procesos ejecutados sobre los datos,
 * sus parámetros, resultados y estado de ejecución.
 */
public class ProcessLog {
    private ObjectId id;
    private String procesoId;
    private String usuarioId;
    private Map<String, Object> parametros;
    private Map<String, Object> resultado;
    private String estado; // PENDIENTE, EN_PROCESO, COMPLETADO, ERROR
    private Date fechaEjecucion;

    // Constructores
    public ProcessLog() {
    }

    public ProcessLog(ObjectId id, String procesoId, String usuarioId, 
                      Map<String, Object> parametros, Map<String, Object> resultado, 
                      String estado, Date fechaEjecucion) {
        this.id = id;
        this.procesoId = procesoId;
        this.usuarioId = usuarioId;
        this.parametros = parametros;
        this.resultado = resultado;
        this.estado = estado;
        this.fechaEjecucion = fechaEjecucion;
    }

    // Getters y Setters
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getProcesoId() {
        return procesoId;
    }

    public void setProcesoId(String procesoId) {
        this.procesoId = procesoId;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Map<String, Object> getParametros() {
        return parametros;
    }

    public void setParametros(Map<String, Object> parametros) {
        this.parametros = parametros;
    }

    public Map<String, Object> getResultado() {
        return resultado;
    }

    public void setResultado(Map<String, Object> resultado) {
        this.resultado = resultado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Date getFechaEjecucion() {
        return fechaEjecucion;
    }

    public void setFechaEjecucion(Date fechaEjecucion) {
        this.fechaEjecucion = fechaEjecucion;
    }

    @Override
    public String toString() {
        return "ProcessLog{" +
                "id=" + id +
                ", procesoId='" + procesoId + '\'' +
                ", usuarioId='" + usuarioId + '\'' +
                ", parametros=" + parametros +
                ", resultado=" + resultado +
                ", estado='" + estado + '\'' +
                ", fechaEjecucion=" + fechaEjecucion +
                '}';
    }
}
