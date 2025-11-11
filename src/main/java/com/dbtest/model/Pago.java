package com.dbtest.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Clase que representa la entidad Pago en la base de datos.
 * Almacena información sobre los pagos realizados a las facturas.
 */
public class Pago {
    private Integer id;
    private Integer facturaId;
    private BigDecimal monto;
    private String metodoPago; // EFECTIVO, TARJETA, TRANSFERENCIA, CUENTA_CORRIENTE
    private Timestamp fechaPago;
    private String comprobante;
    private String observaciones;

    // Constructores
    public Pago() {
    }

    public Pago(Integer id, Integer facturaId, BigDecimal monto, String metodoPago, 
                Timestamp fechaPago, String comprobante, String observaciones) {
        this.id = id;
        this.facturaId = facturaId;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.fechaPago = fechaPago;
        this.comprobante = comprobante;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFacturaId() {
        return facturaId;
    }

    public void setFacturaId(Integer facturaId) {
        this.facturaId = facturaId;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public Timestamp getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(Timestamp fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getComprobante() {
        return comprobante;
    }

    public void setComprobante(String comprobante) {
        this.comprobante = comprobante;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    @Override
    public String toString() {
        return "Pago{" +
                "id=" + id +
                ", facturaId=" + facturaId +
                ", monto=" + monto +
                ", metodoPago='" + metodoPago + '\'' +
                ", fechaPago=" + fechaPago +
                ", comprobante='" + comprobante + '\'' +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}
