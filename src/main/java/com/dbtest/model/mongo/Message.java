package com.dbtest.model.mongo;

import org.bson.types.ObjectId;

import java.util.Date;

/**
 * Documento de MongoDB para mensajería interna.
 * Colección: message
 * 
 * Almacena mensajes entre usuarios, tanto privados como grupales.
 */
public class Message {
    private ObjectId id;
    private String remitenteId;
    private String destinatarioId; // puede ser null para mensajes grupales
    private String tipo; // privado o grupal
    private String contenido;
    private Date fechaEnvio;

    // Constructores
    public Message() {
    }

    public Message(ObjectId id, String remitenteId, String destinatarioId, 
                   String tipo, String contenido, Date fechaEnvio) {
        this.id = id;
        this.remitenteId = remitenteId;
        this.destinatarioId = destinatarioId;
        this.tipo = tipo;
        this.contenido = contenido;
        this.fechaEnvio = fechaEnvio;
    }

    // Getters y Setters
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getRemitenteId() {
        return remitenteId;
    }

    public void setRemitenteId(String remitenteId) {
        this.remitenteId = remitenteId;
    }

    public String getDestinatarioId() {
        return destinatarioId;
    }

    public void setDestinatarioId(String destinatarioId) {
        this.destinatarioId = destinatarioId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Date getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(Date fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", remitenteId='" + remitenteId + '\'' +
                ", destinatarioId='" + destinatarioId + '\'' +
                ", tipo='" + tipo + '\'' +
                ", contenido='" + contenido + '\'' +
                ", fechaEnvio=" + fechaEnvio +
                '}';
    }
}
