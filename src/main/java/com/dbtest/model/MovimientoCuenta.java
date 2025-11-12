package com.dbtest.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Entidad que representa un movimiento en una cuenta corriente.
 */
public class MovimientoCuenta {
    private Integer id;
    private Integer cuentaCorrienteId;
    private String tipo; // ACREDITACION, DEBITO, TRANSFERENCIA
    private BigDecimal monto;
    private String descripcion;
    private Integer facturaId; // Referencia a factura si aplica
    private Timestamp fechaMovimiento;
    private BigDecimal saldoAnterior;
    private BigDecimal saldoNuevo;

    public MovimientoCuenta() {
    }

    public MovimientoCuenta(Integer id, Integer cuentaCorrienteId, String tipo, BigDecimal monto, 
                            String descripcion, Integer facturaId, Timestamp fechaMovimiento) {
        this.id = id;
        this.cuentaCorrienteId = cuentaCorrienteId;
        this.tipo = tipo;
        this.monto = monto;
        this.descripcion = descripcion;
        this.facturaId = facturaId;
        this.fechaMovimiento = fechaMovimiento;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCuentaCorrienteId() {
        return cuentaCorrienteId;
    }

    public void setCuentaCorrienteId(Integer cuentaCorrienteId) {
        this.cuentaCorrienteId = cuentaCorrienteId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getFacturaId() {
        return facturaId;
    }

    public void setFacturaId(Integer facturaId) {
        this.facturaId = facturaId;
    }

    public Timestamp getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void setFechaMovimiento(Timestamp fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }

    public BigDecimal getSaldoAnterior() {
        return saldoAnterior;
    }

    public void setSaldoAnterior(BigDecimal saldoAnterior) {
        this.saldoAnterior = saldoAnterior;
    }

    public BigDecimal getSaldoNuevo() {
        return saldoNuevo;
    }

    public void setSaldoNuevo(BigDecimal saldoNuevo) {
        this.saldoNuevo = saldoNuevo;
    }

    @Override
    public String toString() {
        return "MovimientoCuenta{" +
                "id=" + id +
                ", cuentaCorrienteId=" + cuentaCorrienteId +
                ", tipo='" + tipo + '\'' +
                ", monto=" + monto +
                ", descripcion='" + descripcion + '\'' +
                ", facturaId=" + facturaId +
                ", fechaMovimiento=" + fechaMovimiento +
                '}';
    }
}
