package com.dbtest.model.mongo;

import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;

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
    private List<String> participantesGrupo; // IDs de usuarios en grupo (para tipo=grupal)
    private String nombreGrupo; // Nombre descriptivo del grupo (para tipo=grupal)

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

    public Message(ObjectId id, String remitenteId, String tipo, String contenido, 
                   Date fechaEnvio, List<String> participantesGrupo) {
        this.id = id;
        this.remitenteId = remitenteId;
        this.tipo = tipo;
        this.contenido = contenido;
        this.fechaEnvio = fechaEnvio;
        this.participantesGrupo = participantesGrupo;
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

    public List<String> getParticipantesGrupo() {
        return participantesGrupo;
    }

    public void setParticipantesGrupo(List<String> participantesGrupo) {
        this.participantesGrupo = participantesGrupo;
    }

    public String getNombreGrupo() {
        return nombreGrupo;
    }

    public void setNombreGrupo(String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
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
                ", participantesGrupo=" + participantesGrupo +
                ", nombreGrupo='" + nombreGrupo + '\'' +
                '}';
    }
}
