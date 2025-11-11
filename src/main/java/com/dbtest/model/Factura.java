package com.dbtest.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * Clase que representa la entidad Factura en la base de datos.
 * Almacena información sobre las facturas emitidas a los usuarios.
 */
public class Factura {
    private Integer id;
    private Integer usuarioId;
    private String numeroFactura;
    private String concepto;
    private BigDecimal monto;
    private Timestamp fechaEmision;
    private Date fechaVencimiento;
    private String estado; // PENDIENTE, PAGADA, VENCIDA, CANCELADA

    // Constructores
    public Factura() {
    }

    public Factura(Integer id, Integer usuarioId, String numeroFactura, String concepto, 
                   BigDecimal monto, Timestamp fechaEmision, Date fechaVencimiento, String estado) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.numeroFactura = numeroFactura;
        this.concepto = concepto;
        this.monto = monto;
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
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

    public String getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(String numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Timestamp getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(Timestamp fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public Date getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(Date fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Factura{" +
                "id=" + id +
                ", usuarioId=" + usuarioId +
                ", numeroFactura='" + numeroFactura + '\'' +
                ", concepto='" + concepto + '\'' +
                ", monto=" + monto +
                ", fechaEmision=" + fechaEmision +
                ", fechaVencimiento=" + fechaVencimiento +
                ", estado='" + estado + '\'' +
                '}';
    }
}
