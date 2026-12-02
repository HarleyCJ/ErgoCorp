package com.ergocorp.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "cotizacion_detalles")
public class CotizacionDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cotizacion_id", nullable = false)
    private SolicitudCotizacion cotizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pieza_id", nullable = false)
    private Pieza pieza;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false)
    private Integer cajas = 1;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    public CotizacionDetalle() {
    }

    public CotizacionDetalle(SolicitudCotizacion cotizacion, Pieza pieza, Integer cantidad, Integer cajas,
                             BigDecimal subtotal) {
        this.cotizacion = cotizacion;
        this.pieza = pieza;
        this.cantidad = cantidad;
        this.cajas = cajas;
        this.subtotal = subtotal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SolicitudCotizacion getCotizacion() {
        return cotizacion;
    }

    public void setCotizacion(SolicitudCotizacion cotizacion) {
        this.cotizacion = cotizacion;
    }

    public Pieza getPieza() {
        return pieza;
    }

    public void setPieza(Pieza pieza) {
        this.pieza = pieza;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Integer getCajas() {
        return cajas;
    }

    public void setCajas(Integer cajas) {
        this.cajas = cajas;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
