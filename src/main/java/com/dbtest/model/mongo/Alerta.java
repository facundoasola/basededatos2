package com.dbtest.model.mongo;

import java.util.Date;

/**
 * Clase que representa una alerta dentro de un sensor.
 * Las alertas pueden ser climáticas o técnicas.
 */
public class Alerta {
    private String tipo; // climática o técnica
    private String descripcion;
    private Date fecha;
    private String nivel; // leve, media, crítica

    // Constructores
    public Alerta() {
    }

    public Alerta(String tipo, String descripcion, Date fecha, String nivel) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.nivel = nivel;
    }

    // Getters y Setters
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

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    @Override
    public String toString() {
        return "Alerta{" +
                "tipo='" + tipo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", fecha=" + fecha +
                ", nivel='" + nivel + '\'' +
                '}';
    }
}
