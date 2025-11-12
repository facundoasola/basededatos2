package com.dbtest.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Modelo que representa un Proceso/Consulta en el sistema.
 * Usado para definir los servicios disponibles y sus costos.
 */
public class Proceso {
    private Integer id;
    private String nombre;
    private String descripcion;
    private String tipo; // BATCH, REAL_TIME, SCHEDULED
    private BigDecimal costo; // Costo de ejecución (0 = gratis)
    private String comando;
    private String parametrosDefecto;
    private Integer tiempoEstimadoMinutos;
    private Boolean activo;
    private Timestamp fechaCreacion;

    // Constructores
    public Proceso() {
    }

    public Proceso(Integer id, String nombre, String descripcion, String tipo, BigDecimal costo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.costo = costo;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public String getComando() {
        return comando;
    }

    public void setComando(String comando) {
        this.comando = comando;
    }

    public String getParametrosDefecto() {
        return parametrosDefecto;
    }

    public void setParametrosDefecto(String parametrosDefecto) {
        this.parametrosDefecto = parametrosDefecto;
    }

    public Integer getTiempoEstimadoMinutos() {
        return tiempoEstimadoMinutos;
    }

    public void setTiempoEstimadoMinutos(Integer tiempoEstimadoMinutos) {
        this.tiempoEstimadoMinutos = tiempoEstimadoMinutos;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public String toString() {
        return "Proceso{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", tipo='" + tipo + '\'' +
                ", costo=" + costo +
                ", comando='" + comando + '\'' +
                ", tiempoEstimadoMinutos=" + tiempoEstimadoMinutos +
                ", activo=" + activo +
                '}';
    }
}
