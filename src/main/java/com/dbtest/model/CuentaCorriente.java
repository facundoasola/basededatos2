package com.dbtest.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Clase que representa la entidad CuentaCorriente en la base de datos.
 * Almacena información sobre las cuentas corrientes de los usuarios.
 */
public class CuentaCorriente {
    private Integer id;
    private Integer usuarioId;
    private BigDecimal saldo;
    private BigDecimal limiteCredito;
    private Timestamp fechaApertura;
    private Timestamp ultimaActualizacion;

    // Constructores
    public CuentaCorriente() {
    }

    public CuentaCorriente(Integer id, Integer usuarioId, BigDecimal saldo, BigDecimal limiteCredito, 
                           Timestamp fechaApertura, Timestamp ultimaActualizacion) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.saldo = saldo;
        this.limiteCredito = limiteCredito;
        this.fechaApertura = fechaApertura;
        this.ultimaActualizacion = ultimaActualizacion;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public BigDecimal getLimiteCredito() {
        return limiteCredito;
    }

    public void setLimiteCredito(BigDecimal limiteCredito) {
        this.limiteCredito = limiteCredito;
    }

    public Timestamp getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(Timestamp fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public Timestamp getUltimaActualizacion() {
        return ultimaActualizacion;
    }

    public void setUltimaActualizacion(Timestamp ultimaActualizacion) {
        this.ultimaActualizacion = ultimaActualizacion;
    }

    @Override
    public String toString() {
        return "CuentaCorriente{" +
                "id=" + id +
                ", usuarioId=" + usuarioId +
                ", saldo=" + saldo +
                ", limiteCredito=" + limiteCredito +
                ", fechaApertura=" + fechaApertura +
                ", ultimaActualizacion=" + ultimaActualizacion +
                '}';
    }
}
